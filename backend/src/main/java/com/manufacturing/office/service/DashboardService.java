package com.manufacturing.office.service;

import com.manufacturing.office.mapper.DashboardMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

  private final DashboardMapper dashboardMapper;

  public DashboardService(DashboardMapper dashboardMapper) {
    this.dashboardMapper = dashboardMapper;
  }

  public Map<String, Object> summary() {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("itemCount", dashboardMapper.countItems());
    m.put("inventoryQuantity", dashboardMapper.sumInventoryQuantity());
    m.put("lowStockCount", dashboardMapper.countLowStock());
    m.put("pendingRequisitionCount", dashboardMapper.countByReqStatus("PENDING"));
    m.put("approvedRequisitionCount", dashboardMapper.countByReqStatus("APPROVED"));
    m.put("monthlyFulfilledQuantity", dashboardMapper.countMonthlyFulfilledQuantity());
    return m;
  }

  public List<Map<String, Object>> recentRequisitions() {
    return dashboardMapper.recentRequisitions(8);
  }

  public List<Map<String, Object>> lowStockTop() {
    return dashboardMapper.lowStockTop(8);
  }

  public Map<String, Object> reports() {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("monthlyTrend", dashboardMapper.monthlyTrend());
    m.put("departmentRanking", dashboardMapper.departmentRanking());
    m.put("itemConsumptionRanking", dashboardMapper.itemConsumptionRanking());
    m.put("inventoryAmount", dashboardMapper.inventoryAmountSummary());
    return m;
  }
}
