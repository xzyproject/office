package com.manufacturing.office.service;

import com.manufacturing.office.entity.OperationLog;
import com.manufacturing.office.entity.SysUser;
import com.manufacturing.office.mapper.OperationLogMapper;
import com.manufacturing.office.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class OperationLogService {

  private final OperationLogMapper operationLogMapper;
  private final UserMapper userMapper;

  public OperationLogService(OperationLogMapper operationLogMapper, UserMapper userMapper) {
    this.operationLogMapper = operationLogMapper;
    this.userMapper = userMapper;
  }

  public void record(Long operatorId, String action, String targetType, Long targetId, String detail) {
    OperationLog log = new OperationLog();
    log.setOperatorId(operatorId);
    if (operatorId != null) {
      SysUser user = userMapper.findById(operatorId);
      log.setOperatorName(user != null ? user.getRealName() : null);
    }
    log.setAction(action);
    log.setTargetType(targetType);
    log.setTargetId(targetId);
    log.setDetail(detail);
    operationLogMapper.insert(log);
  }

  public Map<String, Object> page(String keyword, String action, int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 100);
    int offset = (safePage - 1) * safeSize;
    Map<String, Object> res = new LinkedHashMap<>();
    res.put("list", operationLogMapper.list(keyword, action, offset, safeSize));
    res.put("total", operationLogMapper.count(keyword, action));
    res.put("page", safePage);
    res.put("pageSize", safeSize);
    return res;
  }
}
