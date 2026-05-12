package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.SupplyItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ItemMapper {
  List<Map<String, Object>> listWithCategory(@Param("keyword") String keyword, @Param("categoryId") Long categoryId);

  SupplyItem findById(@Param("id") long id);

  int insert(SupplyItem item);

  int update(SupplyItem item);

  int deleteById(@Param("id") long id);

  int countByCategory(@Param("categoryId") long categoryId);

  int countLinesByItemId(@Param("itemId") long itemId);
}
