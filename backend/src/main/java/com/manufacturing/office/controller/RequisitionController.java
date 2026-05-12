package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.dto.ApproveRequest;
import com.manufacturing.office.dto.RejectRequest;
import com.manufacturing.office.dto.RequisitionCreateRequest;
import com.manufacturing.office.service.RequisitionService;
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
@RequestMapping("/api/requisitions")
public class RequisitionController {

  private final RequisitionService requisitionService;

  public RequisitionController(RequisitionService requisitionService) {
    this.requisitionService = requisitionService;
  }

  @GetMapping
  public ApiResult<List<Map<String, Object>>> list(
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String keyword,
      @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
      @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    return ApiResult.ok(requisitionService.list(userId, role, status, keyword));
  }

  @GetMapping("/{id}")
  public ApiResult<Map<String, Object>> detail(@PathVariable long id,
                                               @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                               @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    return ApiResult.ok(requisitionService.detail(id, userId, role));
  }

  @PostMapping
  public ApiResult<Map<String, Long>> create(
      @RequestBody RequisitionCreateRequest body,
      @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId) {
    long id = requisitionService.create(userId, body);
    return ApiResult.ok(Map.of("id", id));
  }

  @PostMapping("/{id}/submit")
  public ApiResult<Void> submit(@PathVariable long id,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId) {
    requisitionService.submit(id, userId);
    return ApiResult.ok();
  }

  @PostMapping("/{id}/approve")
  public ApiResult<Void> approve(@PathVariable long id,
                                 @RequestBody(required = false) ApproveRequest body,
                                 @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                 @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    if (body == null) {
      body = new ApproveRequest();
    }
    requisitionService.approve(id, userId, role, body);
    return ApiResult.ok();
  }

  @PostMapping("/{id}/reject")
  public ApiResult<Void> reject(@PathVariable long id,
                                @RequestBody(required = false) RejectRequest body,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    if (body == null) {
      body = new RejectRequest();
    }
    requisitionService.reject(id, userId, role, body);
    return ApiResult.ok();
  }

  @PostMapping("/{id}/fulfill")
  public ApiResult<Void> fulfill(@PathVariable long id,
                                 @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
                                 @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    requisitionService.fulfill(id, userId, role);
    return ApiResult.ok();
  }
}
