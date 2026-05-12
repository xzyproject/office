package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.InventoryTx;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface InventoryTxMapper {
  int insert(InventoryTx tx);

  List<Map<String, Object>> list(@Param("keyword") String keyword, @Param("reason") String reason,
                                 @Param("itemId") Long itemId, @Param("offset") int offset,
                                 @Param("limit") int limit);

  int count(@Param("keyword") String keyword, @Param("reason") String reason, @Param("itemId") Long itemId);

  int countByItemId(@Param("itemId") long itemId);
}
