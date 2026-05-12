package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.SupplyCategory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CategoryMapper {
  List<SupplyCategory> listAll(@Param("keyword") String keyword);

  int insert(SupplyCategory c);

  int update(SupplyCategory c);

  int deleteById(@Param("id") long id);
}
