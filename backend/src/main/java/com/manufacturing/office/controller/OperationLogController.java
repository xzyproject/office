package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.service.OperationLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/logs")
public class OperationLogController {

  private final OperationLogService operationLogService;

  public OperationLogController(OperationLogService operationLogService) {
    this.operationLogService = operationLogService;
  }

  @GetMapping
  public ApiResult<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String action,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    if (!"ADMIN".equals(role)) {
      throw new BusinessException(403, "仅管理员可查看操作日志");
    }
    return ApiResult.ok(operationLogService.page(keyword, action, page, pageSize));
  }
}
