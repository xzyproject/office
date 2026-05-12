package com.manufacturing.office.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具服务。
 * 登录成功时创建 token；访问接口时解析 token，判断用户是谁、是什么角色。
 */
@Service
public class JwtService {

  /**
   * 签名密钥来自配置文件。真实项目中不要使用过短或公开的密钥。
   */
  @Value("${jwt.secret}")
  private String secret;

  /**
   * token 有效期，默认 72 小时。
   */
  @Value("${jwt.expire-hours:72}")
  private long expireHours;

  public String createToken(long userId, String username, String role) {
    Date now = new Date();
    Date exp = new Date(now.getTime() + expireHours * 3600_000L);
    return Jwts.builder()
        // subject 通常放用户唯一标识，这里放 userId。
        .setSubject(String.valueOf(userId))
        // claim 是自定义载荷，后续拦截器会从这里取用户名和角色。
        .claim("username", username)
        .claim("role", role)
        .setIssuedAt(now)
        .setExpiration(exp)
        .signWith(signingKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  public Claims parse(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(signingKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
  }

  private SecretKey signingKey() {
    byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
