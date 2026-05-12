package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.entity.SupplyItem;
import com.manufacturing.office.service.ItemService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/items")
public class ItemController {

  private final ItemService itemService;

  public ItemController(ItemService itemService) {
    this.itemService = itemService;
  }

  @GetMapping
  public ApiResult<List<Map<String, Object>>> list(@RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) Long categoryId) {
    return ApiResult.ok(itemService.list(keyword, categoryId));
  }

  @PostMapping
  public ApiResult<Void> save(@RequestBody SupplyItem body,
                              @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                              @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    requireAdminOrManager(role);
    itemService.save(body, userId);
    return ApiResult.ok();
  }

  @DeleteMapping("/{id}")
  public ApiResult<Void> delete(@PathVariable long id,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    requireAdminOrManager(role);
    itemService.delete(id, userId);
    return ApiResult.ok();
  }

  private static void requireAdminOrManager(String role) {
    if (!"ADMIN".equals(role) && !"MANAGER".equals(role)) {
      throw new BusinessException(403, "无权限");
    }
  }
}
