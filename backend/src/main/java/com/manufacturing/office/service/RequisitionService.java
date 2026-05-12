package com.manufacturing.office.service;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.dto.ApproveRequest;
import com.manufacturing.office.dto.RejectRequest;
import com.manufacturing.office.dto.RequisitionCreateRequest;
import com.manufacturing.office.entity.Inventory;
import com.manufacturing.office.entity.Requisition;
import com.manufacturing.office.entity.RequisitionLine;
import com.manufacturing.office.entity.SysUser;
import com.manufacturing.office.mapper.InventoryMapper;
import com.manufacturing.office.mapper.RequisitionLineMapper;
import com.manufacturing.office.mapper.RequisitionMapper;
import com.manufacturing.office.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 领用申请业务层。
 * 覆盖完整流程：创建草稿 -> 提交审批 -> 审批/驳回 -> 确认发放 -> 扣减库存。
 */
@Service
public class RequisitionService {

  private final RequisitionMapper requisitionMapper;
  private final RequisitionLineMapper lineMapper;
  private final UserMapper userMapper;
  private final InventoryMapper inventoryMapper;
  private final InventoryService inventoryService;
  private final OperationLogService operationLogService;

  public RequisitionService(RequisitionMapper requisitionMapper, RequisitionLineMapper lineMapper,
                            UserMapper userMapper, InventoryMapper inventoryMapper,
                            InventoryService inventoryService, OperationLogService operationLogService) {
    this.requisitionMapper = requisitionMapper;
    this.lineMapper = lineMapper;
    this.userMapper = userMapper;
    this.inventoryMapper = inventoryMapper;
    this.inventoryService = inventoryService;
    this.operationLogService = operationLogService;
  }

  public List<Map<String, Object>> list(long userId, String role, String status, String keyword) {
    return requisitionMapper.listForUser(userId, role, status, keyword);
  }

  public Map<String, Object> detail(long id, long userId, String role) {
    Requisition r = requisitionMapper.findById(id);
    if (r == null) {
      throw new BusinessException(404, "申请单不存在");
    }
    // 员工只能看自己的申请；主管/管理员可查看全部申请。
    if ("STAFF".equals(role) && !r.getApplicantId().equals(userId)) {
      throw new BusinessException(403, "只能查看本人申请单");
    }
    Map<String, Object> m = requisitionMapper.detailHeader(id);
    m.put("lines", lineMapper.findLinesWithItem(id));
    return m;
  }

  /**
   * 创建申请草稿。
   * 先插入申请单主表，再插入多行明细。
   */
  @Transactional
  public long create(long userId, RequisitionCreateRequest req) {
    SysUser u = userMapper.findById(userId);
    if (u == null) {
      throw new BusinessException(401, "用户不存在");
    }
    if (req.getLines() == null || req.getLines().isEmpty()) {
      throw new BusinessException("请至少添加一行领用明细");
    }
    long deptId = req.getDeptId() != null ? req.getDeptId() : u.getDeptId();
    Requisition r = new Requisition();
    r.setApplicantId(userId);
    r.setDeptId(deptId);
    r.setStatus("DRAFT");
    r.setRemark(req.getRemark());
    requisitionMapper.insert(r);
    for (RequisitionCreateRequest.Line line : req.getLines()) {
      if (line.getQtyRequested() <= 0) {
        throw new BusinessException("领用数量必须大于 0");
      }
      RequisitionLine rl = new RequisitionLine();
      rl.setRequisitionId(r.getId());
      rl.setItemId(line.getItemId());
      rl.setQtyRequested(line.getQtyRequested());
      rl.setQtyApproved(null);
      lineMapper.insert(rl);
    }
    operationLogService.record(userId, "CREATE_REQUISITION", "REQUISITION", r.getId(), "创建领用申请草稿");
    return r.getId();
  }

  @Transactional
  public void submit(long id, long userId) {
    // 只有本人名下的草稿才能提交，避免提交他人的申请或重复提交。
    Requisition r = loadOwnedDraft(id, userId);
    int n = requisitionMapper.updateToPending(r.getId());
    if (n == 0) {
      throw new BusinessException("提交失败，状态已不是草稿");
    }
    operationLogService.record(userId, "SUBMIT_REQUISITION", "REQUISITION", id, "提交领用申请");
  }

  /**
   * 审批通过申请。
   * 如果前端传了每行批准数量，就按传入数量审批；否则默认全部按申请数量批准。
   */
  @Transactional
  public void approve(long id, long approverId, String role, ApproveRequest body) {
    assertManager(role);
    Requisition r = requisitionMapper.findById(id);
    if (r == null || !"PENDING".equals(r.getStatus())) {
      throw new BusinessException("仅待审批的申请可审批");
    }
    List<RequisitionLine> dbLines = lineMapper.findByRequisitionId(id);
    Map<Long, RequisitionLine> byId = dbLines.stream().collect(Collectors.toMap(RequisitionLine::getId, x -> x));
    if (body.getLines() != null) {
      for (ApproveRequest.LineApprove la : body.getLines()) {
        RequisitionLine line = byId.get(la.getLineId());
        if (line == null) {
          throw new BusinessException("无效的行 ID: " + la.getLineId());
        }
        int approved = la.getQtyApproved() != null ? la.getQtyApproved() : line.getQtyRequested();
        if (approved < 0 || approved > line.getQtyRequested()) {
          throw new BusinessException("批准数量不合法");
        }
        lineMapper.updateQtyApproved(la.getLineId(), approved);
      }
    } else {
      for (RequisitionLine line : dbLines) {
        lineMapper.updateQtyApproved(line.getId(), line.getQtyRequested());
      }
    }
    int n = requisitionMapper.updateToApproved(id, approverId, LocalDateTime.now(), body.getApproveNote());
    if (n == 0) {
      throw new BusinessException("审批失败");
    }
    operationLogService.record(approverId, "APPROVE_REQUISITION", "REQUISITION", id, "审批通过");
  }

  @Transactional
  public void reject(long id, long approverId, String role, RejectRequest body) {
    assertManager(role);
    Requisition r = requisitionMapper.findById(id);
    if (r == null || !"PENDING".equals(r.getStatus())) {
      throw new BusinessException("仅待审批的申请可驳回");
    }
    String note = body.getNote() != null ? body.getNote().trim() : "";
    if (note.isEmpty()) {
      throw new BusinessException("驳回原因不能为空");
    }
    int n = requisitionMapper.updateToRejected(id, approverId, LocalDateTime.now(), note);
    if (n == 0) {
      throw new BusinessException("驳回失败");
    }
    operationLogService.record(approverId, "REJECT_REQUISITION", "REQUISITION", id, "驳回申请：" + note);
  }

  /**
   * 确认发放。
   * 先检查所有明细库存是否充足，再统一扣减库存，避免扣了一部分才发现另一行库存不足。
   */
  @Transactional
  public void fulfill(long id, long operatorId, String role) {
    assertManager(role);
    Requisition r = requisitionMapper.findById(id);
    if (r == null || !"APPROVED".equals(r.getStatus())) {
      throw new BusinessException("仅已批准的发放单可确认发放");
    }
    List<RequisitionLine> lines = lineMapper.findByRequisitionId(id);
    for (RequisitionLine line : lines) {
      int out = line.getQtyApproved() != null ? line.getQtyApproved() : line.getQtyRequested();
      if (out <= 0) {
        continue;
      }
      Inventory inv = inventoryMapper.findByItemId(line.getItemId());
      if (inv == null) {
        throw new BusinessException("库存不存在: 用品 " + line.getItemId());
      }
      if (inv.getQuantity() < out) {
        throw new BusinessException("库存不足，无法发放: 用品行 " + line.getId());
      }
    }
    for (RequisitionLine line : lines) {
      int out = line.getQtyApproved() != null ? line.getQtyApproved() : line.getQtyRequested();
      if (out <= 0) {
        continue;
      }
      Inventory inv = inventoryMapper.findByItemId(line.getItemId());
      int before = inv.getQuantity();
      int after = before - out;
      inventoryMapper.addQuantity(line.getItemId(), -out);
      inventoryService.recordTx(line.getItemId(), -out, before, after, "REQUISITION", id, operatorId, "领用单 " + id);
    }
    int n = requisitionMapper.updateToFulfilled(id, operatorId, LocalDateTime.now());
    if (n == 0) {
      throw new BusinessException("发放确认失败");
    }
    operationLogService.record(operatorId, "FULFILL_REQUISITION", "REQUISITION", id, "确认发放并扣减库存");
  }

  private void assertManager(String role) {
    if (!"ADMIN".equals(role) && !"MANAGER".equals(role)) {
      throw new BusinessException(403, "无审批/发放权限");
    }
  }

  private Requisition loadOwnedDraft(long id, long userId) {
    Requisition r = requisitionMapper.findById(id);
    if (r == null) {
      throw new BusinessException(404, "申请单不存在");
    }
    if (!r.getApplicantId().equals(userId)) {
      throw new BusinessException(403, "只能操作本人申请单");
    }
    if (!"DRAFT".equals(r.getStatus())) {
      throw new BusinessException("仅草稿可提交审批");
    }
    return r;
  }
}
