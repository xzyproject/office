package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.OperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface OperationLogMapper {
  int insert(OperationLog log);

  List<Map<String, Object>> list(@Param("keyword") String keyword, @Param("action") String action,
                                 @Param("offset") int offset, @Param("limit") int limit);

  int count(@Param("keyword") String keyword, @Param("action") String action);
}
