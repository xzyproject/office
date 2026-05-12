package com.manufacturing.office.service;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.dto.AgentChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Map;

/**
 * 智能客服业务层。
 * 它不直接调用大模型，而是通过 HTTP 调用单独运行的 Python agent 服务。
 */
@Service
public class AgentService {

  private final RestTemplate restTemplate;

  /**
   * Python agent 的基础地址来自 application.properties，例如 http://localhost:8000。
   */
  @Value("${agent.base-url}")
  private String agentBaseUrl;

  public AgentService(RestTemplateBuilder restTemplateBuilder) {
    this.restTemplate = restTemplateBuilder
        // 连接超时短一些，避免 agent 没启动时后端一直卡住。
        .setConnectTimeout(Duration.ofSeconds(3))
        // 大模型回复可能需要一些时间，所以读取超时比连接超时更长。
        .setReadTimeout(Duration.ofSeconds(30))
        .build();
  }

  /**
   * 校验用户输入，并把当前登录用户上下文一起转发给 agent。
   */
  public AgentChatResponse chat(long userId, String username, String role, String message) {
    if (!StringUtils.hasText(message)) {
      throw new BusinessException(400, "请输入咨询内容");
    }

    Map<String, Object> requestBody = Map.of(
        "userId", userId,
        "username", username,
        "role", role,
        "message", message.trim()
    );

    try {
      AgentChatResponse response = restTemplate.postForObject(
          agentBaseUrl + "/chat",
          requestBody,
          AgentChatResponse.class
      );
      // agent 返回空内容时，给前端一个统一友好的提示。
      if (response == null || !StringUtils.hasText(response.getReply())) {
        return new AgentChatResponse("智能客服服务暂时不可用，请稍后再试。");
      }
      return response;
    } catch (RestClientException e) {
      // 网络错误、超时、agent 未启动等情况都不会把技术异常暴露给普通用户。
      return new AgentChatResponse("智能客服服务暂时不可用，请稍后再试。");
    }
  }
}
