package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.RequisitionLine;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface RequisitionLineMapper {
  int insert(RequisitionLine line);

  List<RequisitionLine> findByRequisitionId(@Param("reqId") long reqId);

  int updateQtyApproved(@Param("id") long id, @Param("qtyApproved") Integer qtyApproved);

  List<Map<String, Object>> findLinesWithItem(@Param("reqId") long reqId);
}
