package com.manufacturing.office.service;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.dto.UserSaveRequest;
import com.manufacturing.office.entity.SysUser;
import com.manufacturing.office.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class UserService {

  private final UserMapper userMapper;
  private final OperationLogService operationLogService;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public UserService(UserMapper userMapper, OperationLogService operationLogService) {
    this.userMapper = userMapper;
    this.operationLogService = operationLogService;
  }

  public List<Map<String, Object>> list(String keyword, String role, Long deptId) {
    return userMapper.list(keyword, role, deptId);
  }

  @Transactional
  public void save(UserSaveRequest req, long operatorId) {
    validate(req);
    SysUser user = new SysUser();
    user.setId(req.getId());
    user.setDeptId(req.getDeptId());
    user.setUsername(req.getUsername());
    user.setRealName(req.getRealName());
    user.setRole(req.getRole());
    user.setActive(req.getActive() == null || req.getActive());
    if (req.getId() == null) {
      if (req.getPassword() == null || req.getPassword().isBlank()) {
        throw new BusinessException("新增用户必须设置密码");
      }
      user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
      userMapper.insert(user);
      operationLogService.record(operatorId, "CREATE_USER", "USER", user.getId(), "新增用户：" + user.getUsername());
    } else {
      userMapper.update(user);
      if (req.getPassword() != null && !req.getPassword().isBlank()) {
        userMapper.updatePassword(req.getId(), passwordEncoder.encode(req.getPassword()));
      }
      operationLogService.record(operatorId, "UPDATE_USER", "USER", req.getId(), "编辑用户：" + req.getUsername());
    }
  }

  @Transactional
  public void updateActive(long id, boolean active, long operatorId) {
    userMapper.updateActive(id, active);
    operationLogService.record(operatorId, active ? "ENABLE_USER" : "DISABLE_USER", "USER", id,
        active ? "启用用户" : "停用用户");
  }

  private void validate(UserSaveRequest req) {
    if (req.getDeptId() == null) {
      throw new BusinessException("请选择部门");
    }
    if (req.getUsername() == null || req.getUsername().isBlank()) {
      throw new BusinessException("用户名不能为空");
    }
    if (req.getRealName() == null || req.getRealName().isBlank()) {
      throw new BusinessException("姓名不能为空");
    }
    if (!"ADMIN".equals(req.getRole()) && !"MANAGER".equals(req.getRole()) && !"STAFF".equals(req.getRole())) {
      throw new BusinessException("角色不正确");
    }
  }
}
