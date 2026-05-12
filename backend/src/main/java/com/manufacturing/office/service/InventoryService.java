package com.manufacturing.office.service;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.entity.Inventory;
import com.manufacturing.office.entity.InventoryTx;
import com.manufacturing.office.mapper.InventoryMapper;
import com.manufacturing.office.mapper.InventoryTxMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 库存业务层。
 * 负责库存查询、低库存预警、库存调整和库存流水记录。
 */
@Service
public class InventoryService {

  private final InventoryMapper inventoryMapper;
  private final InventoryTxMapper inventoryTxMapper;
  private final OperationLogService operationLogService;

  public InventoryService(InventoryMapper inventoryMapper, InventoryTxMapper inventoryTxMapper,
                          OperationLogService operationLogService) {
    this.inventoryMapper = inventoryMapper;
    this.inventoryTxMapper = inventoryTxMapper;
    this.operationLogService = operationLogService;
  }

  public List<Map<String, Object>> list(String keyword, Long categoryId, String status) {
    return inventoryMapper.listView(keyword, categoryId, status);
  }

  public List<Map<String, Object>> lowStock() {
    return inventoryMapper.lowStock();
  }

  public Map<String, Object> txPage(String keyword, String reason, Long itemId, int page, int pageSize) {
    // 对分页参数做保护，避免 page=0、pageSize 特别大导致查询异常或性能问题。
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 100);
    int offset = (safePage - 1) * safeSize;
    Map<String, Object> res = new LinkedHashMap<>();
    res.put("list", inventoryTxMapper.list(keyword, reason, itemId, offset, safeSize));
    res.put("total", inventoryTxMapper.count(keyword, reason, itemId));
    res.put("page", safePage);
    res.put("pageSize", safeSize);
    return res;
  }

  /**
   * 手工调整库存。
   * @Transactional 保证库存数量和库存流水要么同时写入成功，要么同时回滚。
   */
  @Transactional
  public void adjust(long itemId, int delta, String type, long operatorId, String note) {
    if (delta == 0) {
      throw new BusinessException("调整数量不能为 0");
    }
    String reason = normalizeType(type, delta);
    Inventory inv = inventoryMapper.findByItemId(itemId);
    if (inv == null) {
      throw new BusinessException("库存记录不存在");
    }
    int before = inv.getQuantity();
    int next = before + delta;
    if (next < 0) {
      throw new BusinessException("库存不足，无法出库");
    }
    inventoryMapper.addQuantity(itemId, delta);
    recordTx(itemId, delta, before, next, reason, null, operatorId, note);
    operationLogService.record(operatorId, "STOCK_ADJUST", "INVENTORY", itemId,
        "库存调整：" + reason + "，数量变动 " + delta);
  }

  /**
   * 记录库存流水。
   * delta 正数表示入库，负数表示出库；before/after 方便以后追踪库存变化。
   */
  public void recordTx(long itemId, int delta, int before, int after, String reason,
                       Long refId, long operatorId, String note) {
    InventoryTx tx = new InventoryTx();
    tx.setItemId(itemId);
    tx.setDelta(delta);
    tx.setBeforeQuantity(before);
    tx.setAfterQuantity(after);
    tx.setReason(reason);
    tx.setRefId(refId);
    tx.setOperatorId(operatorId);
    tx.setNote(note);
    inventoryTxMapper.insert(tx);
  }

  private String normalizeType(String type, int delta) {
    if (type == null || type.isBlank()) {
      return delta > 0 ? "INBOUND" : "MANUAL_OUT";
    }
    return switch (type) {
      case "INBOUND", "STOCKTAKE", "DAMAGE", "MANUAL_OUT" -> type;
      default -> throw new BusinessException("库存调整类型不正确");
    };
  }
}
