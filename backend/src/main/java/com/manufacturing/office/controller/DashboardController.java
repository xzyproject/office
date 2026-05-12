package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/summary")
  public ApiResult<Map<String, Object>> summary() {
    return ApiResult.ok(dashboardService.summary());
  }

  @GetMapping("/recent-requisitions")
  public ApiResult<List<Map<String, Object>>> recentRequisitions() {
    return ApiResult.ok(dashboardService.recentRequisitions());
  }

  @GetMapping("/low-stock")
  public ApiResult<List<Map<String, Object>>> lowStockTop() {
    return ApiResult.ok(dashboardService.lowStockTop());
  }

  @GetMapping("/reports")
  public ApiResult<Map<String, Object>> reports() {
    return ApiResult.ok(dashboardService.reports());
  }
}
