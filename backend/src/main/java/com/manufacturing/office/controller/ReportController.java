package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

  private final DashboardService dashboardService;

  public ReportController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping
  public ApiResult<Map<String, Object>> reports(@RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    if (!"ADMIN".equals(role) && !"MANAGER".equals(role)) {
      throw new BusinessException(403, "无权查看统计报表");
    }
    return ApiResult.ok(dashboardService.reports());
  }
}
