package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.dto.InventoryAdjustRequest;
import com.manufacturing.office.service.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

  private final InventoryService inventoryService;

  public InventoryController(InventoryService inventoryService) {
    this.inventoryService = inventoryService;
  }

  @GetMapping
  public ApiResult<List<Map<String, Object>>> list(@RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) Long categoryId,
                                                   @RequestParam(required = false) String status) {
    return ApiResult.ok(inventoryService.list(keyword, categoryId, status));
  }

  @GetMapping("/low-stock")
  public ApiResult<List<Map<String, Object>>> lowStock() {
    return ApiResult.ok(inventoryService.lowStock());
  }

  @GetMapping("/transactions")
  public ApiResult<Map<String, Object>> transactions(@RequestParam(required = false) String keyword,
                                                     @RequestParam(required = false) String reason,
                                                     @RequestParam(required = false) Long itemId,
                                                     @RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int pageSize) {
    return ApiResult.ok(inventoryService.txPage(keyword, reason, itemId, page, pageSize));
  }

  @PostMapping("/adjust")
  public ApiResult<Void> adjust(@RequestBody InventoryAdjustRequest body,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    requireAdminOrManager(role);
    inventoryService.adjust(body.getItemId(), body.getDelta(), body.getType(), userId,
        body.getNote() != null ? body.getNote() : "");
    return ApiResult.ok();
  }

  private static void requireAdminOrManager(String role) {
    if (!"ADMIN".equals(role) && !"MANAGER".equals(role)) {
      throw new BusinessException(403, "无权限");
    }
  }
}
