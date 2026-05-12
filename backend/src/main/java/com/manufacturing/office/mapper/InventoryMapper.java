package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.Inventory;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface InventoryMapper {
  List<Map<String, Object>> listView(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
                                     @Param("status") String status);

  Inventory findByItemId(@Param("itemId") long itemId);

  int insertRow(@Param("itemId") long itemId, @Param("quantity") int quantity);

  int addQuantity(@Param("itemId") long itemId, @Param("delta") int delta);

  int deleteByItemId(@Param("itemId") long itemId);

  List<Map<String, Object>> lowStock();
}
