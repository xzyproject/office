package com.manufacturing.office.config;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 登录拦截器。
 * 每次访问受保护的 /api/** 接口时，先验证 Authorization 头中的 token。
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

  /**
   * 这些常量是放入 request attribute 的 key，Controller 可通过 @RequestAttribute 读取当前用户信息。
   */
  public static final String ATTR_USER_ID = "currentUserId";
  public static final String ATTR_ROLE = "currentRole";
  public static final String ATTR_USERNAME = "currentUsername";

  private final JwtService jwtService;

  public JwtAuthInterceptor(JwtService jwtService) {
    this.jwtService = jwtService;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    // 浏览器跨域预检请求不携带业务 token，这里直接放行。
    if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
      return true;
    }
    String header = request.getHeader("Authorization");
    if (header == null || !header.startsWith("Bearer ")) {
      throw new BusinessException(401, "未登录或令牌缺失");
    }
    String token = header.substring(7);
    try {
      var claims = jwtService.parse(token);
      request.setAttribute(ATTR_USER_ID, Long.parseLong(claims.getSubject()));
      request.setAttribute(ATTR_ROLE, claims.get("role", String.class));
      request.setAttribute(ATTR_USERNAME, claims.get("username", String.class));
    } catch (JwtException | IllegalArgumentException e) {
      throw new BusinessException(401, "登录已失效，请重新登录");
    }
    return true;
  }
}
