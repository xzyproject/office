package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.entity.SupplyCategory;
import com.manufacturing.office.service.CategoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

  private final CategoryService categoryService;

  public CategoryController(CategoryService categoryService) {
    this.categoryService = categoryService;
  }

  @GetMapping
  public ApiResult<List<SupplyCategory>> list(@RequestParam(required = false) String keyword) {
    return ApiResult.ok(categoryService.list(keyword));
  }

  @PostMapping
  public ApiResult<Void> save(@RequestBody SupplyCategory body,
                              @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                              @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    requireAdminOrManager(role);
    categoryService.save(body, userId);
    return ApiResult.ok();
  }

  @DeleteMapping("/{id}")
  public ApiResult<Void> delete(@PathVariable long id,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    requireAdminOrManager(role);
    categoryService.delete(id, userId);
    return ApiResult.ok();
  }

  private static void requireAdminOrManager(String role) {
    if (!"ADMIN".equals(role) && !"MANAGER".equals(role)) {
      throw new BusinessException(403, "无权限");
    }
  }
}
