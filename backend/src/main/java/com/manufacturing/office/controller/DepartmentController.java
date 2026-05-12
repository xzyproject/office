package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.entity.Department;
import com.manufacturing.office.service.DepartmentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

  private final DepartmentService departmentService;

  public DepartmentController(DepartmentService departmentService) {
    this.departmentService = departmentService;
  }

  @GetMapping
  public ApiResult<List<Department>> list() {
    return ApiResult.ok(departmentService.list());
  }

  @PostMapping
  public ApiResult<Void> save(@RequestBody Department body,
                              @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                              @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    requireAdmin(role);
    departmentService.save(body, userId);
    return ApiResult.ok();
  }

  @DeleteMapping("/{id}")
  public ApiResult<Void> delete(@PathVariable long id,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    requireAdmin(role);
    departmentService.delete(id, userId);
    return ApiResult.ok();
  }

  private static void requireAdmin(String role) {
    if (!"ADMIN".equals(role)) {
      throw new BusinessException(403, "仅管理员可维护部门");
    }
  }
}
