package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface UserMapper {
  SysUser findByUsername(@Param("username") String username);

  SysUser findById(@Param("id") Long id);

  List<Map<String, Object>> list(@Param("keyword") String keyword, @Param("role") String role,
                                 @Param("deptId") Long deptId);

  int insert(SysUser user);

  int update(SysUser user);

  int updatePassword(@Param("id") long id, @Param("passwordHash") String passwordHash);

  int updateActive(@Param("id") long id, @Param("active") boolean active);
}
