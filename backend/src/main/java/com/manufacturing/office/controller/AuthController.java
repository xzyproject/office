package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.dto.LoginRequest;
import com.manufacturing.office.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  public ApiResult<Map<String, Object>> login(@RequestBody LoginRequest body) {
    return ApiResult.ok(authService.login(body.getUsername(), body.getPassword()));
  }

  @GetMapping("/me")
  public ApiResult<Map<String, Object>> me(@RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId) {
    return ApiResult.ok(authService.profile(userId));
  }
}
