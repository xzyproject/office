package com.manufacturing.office.controller;

import com.manufacturing.office.common.ApiResult;
import com.manufacturing.office.config.JwtAuthInterceptor;
import com.manufacturing.office.dto.AgentChatRequest;
import com.manufacturing.office.dto.AgentChatResponse;
import com.manufacturing.office.service.AgentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 智能客服接口层。
 * 前端只访问 Spring Boot 后端，由后端再把问题转发给 Python agent 服务。
 */
@RestController
@RequestMapping("/api/agent")
public class AgentController {

  private final AgentService agentService;

  public AgentController(AgentService agentService) {
    this.agentService = agentService;
  }

  /**
   * 接收前端聊天内容。
   * userId、username、role 不是前端传的，而是 JwtAuthInterceptor 验证 token 后放入 request 的，
   * 这样可以防止用户在前端伪造自己的身份或角色。
   */
  @PostMapping("/chat")
  public ApiResult<AgentChatResponse> chat(
      @RequestBody AgentChatRequest body,
      @RequestAttribute(JwtAuthInterceptor.ATTR_USER_ID) long userId,
      @RequestAttribute(JwtAuthInterceptor.ATTR_USERNAME) String username,
      @RequestAttribute(JwtAuthInterceptor.ATTR_ROLE) String role) {
    return ApiResult.ok(agentService.chat(userId, username, role, body == null ? null : body.getMessage()));
  }
}
