package com.manufacturing.office.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface DashboardMapper {
  int countItems();

  int sumInventoryQuantity();

  int countLowStock();

  int countByReqStatus(@Param("status") String status);

  int countMonthlyFulfilledQuantity();

  List<Map<String, Object>> recentRequisitions(@Param("limit") int limit);

  List<Map<String, Object>> lowStockTop(@Param("limit") int limit);

  List<Map<String, Object>> monthlyTrend();

  List<Map<String, Object>> departmentRanking();

  List<Map<String, Object>> itemConsumptionRanking();

  Map<String, Object> inventoryAmountSummary();
}
