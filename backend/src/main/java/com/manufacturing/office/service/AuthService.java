package com.manufacturing.office.service;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.entity.SysUser;
import com.manufacturing.office.mapper.UserMapper;
import com.manufacturing.office.security.JwtService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {

  private final UserMapper userMapper;
  private final JwtService jwtService;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public AuthService(UserMapper userMapper, JwtService jwtService) {
    this.userMapper = userMapper;
    this.jwtService = jwtService;
  }

  public Map<String, Object> login(String username, String password) {
    SysUser u = userMapper.findByUsername(username);
    if (u == null || !passwordEncoder.matches(password, u.getPasswordHash())) {
      throw new BusinessException(401, "用户名或密码错误");
    }
    String token = jwtService.createToken(u.getId(), u.getUsername(), u.getRole());
    Map<String, Object> user = new LinkedHashMap<>();
    user.put("id", u.getId());
    user.put("username", u.getUsername());
    user.put("realName", u.getRealName());
    user.put("role", u.getRole());
    user.put("deptId", u.getDeptId());
    Map<String, Object> res = new LinkedHashMap<>();
    res.put("token", token);
    res.put("user", user);
    return res;
  }

  public Map<String, Object> profile(long userId) {
    SysUser u = userMapper.findById(userId);
    if (u == null || Boolean.FALSE.equals(u.getActive())) {
      throw new BusinessException(401, "用户不存在或已停用");
    }
    Map<String, Object> user = new LinkedHashMap<>();
    user.put("id", u.getId());
    user.put("username", u.getUsername());
    user.put("realName", u.getRealName());
    user.put("role", u.getRole());
    user.put("deptId", u.getDeptId());
    return user;
  }
}
