package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DepartmentMapper {
  List<Department> listAll();

  int insert(Department department);

  int update(Department department);

  int deleteById(@Param("id") long id);

  int countUsers(@Param("id") long id);
}
