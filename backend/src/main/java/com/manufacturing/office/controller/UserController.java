package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.dto.UserSaveRequest;
import com.manufacturing.office.service.UserService;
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
@RequestMapping("/api/users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping
  public ApiResult<List<Map<String, Object>>> list(@RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) String role,
                                                   @RequestParam(required = false) Long deptId,
                                                   @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String currentRole) {
    requireAdmin(currentRole);
    return ApiResult.ok(userService.list(keyword, role, deptId));
  }

  @PostMapping
  public ApiResult<Void> save(@RequestBody UserSaveRequest body,
                              @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                              @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String currentRole) {
    requireAdmin(currentRole);
    userService.save(body, userId);
    return ApiResult.ok();
  }

  @PostMapping("/{id}/active")
  public ApiResult<Void> active(@PathVariable long id,
                                @RequestParam boolean active,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String currentRole) {
    requireAdmin(currentRole);
    userService.updateActive(id, active, userId);
    return ApiResult.ok();
  }

  private static void requireAdmin(String role) {
    if (!"ADMIN".equals(role)) {
      throw new BusinessException(403, "仅管理员可维护用户");
    }
  }
}
