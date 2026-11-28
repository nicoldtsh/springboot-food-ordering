package com.bootcamp.food.project_food_ordering.controller.impl;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import com.bootcamp.food.project_food_ordering.controller.AuthOperation;
import com.bootcamp.food.project_food_ordering.dto.account.AccountDTO;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.mapper.DTOMapper;
import com.bootcamp.food.project_food_ordering.model.dto.LoginRequest;
import com.bootcamp.food.project_food_ordering.model.dto.RegisterRequest;
import com.bootcamp.food.project_food_ordering.service.AuthService;
import com.bootcamp.food.project_food_ordering.service.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class AuthController implements AuthOperation {

  private final AuthService authService;
  private final JwtService jwtService;
  private final DTOMapper dtoMapper;

  @Override
  public ResponseEntity<?> register(RegisterRequest request,
      HttpServletResponse response) {
    try {
      AccountEntity account = authService.register(request);
      setJwtCookie(response, jwtService.generateToken(account));
      return ResponseEntity.ok(this.dtoMapper.map(account));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> login(LoginRequest request,
      HttpServletResponse response) {
    try {
      AccountEntity account = authService.login(request);
      setJwtCookie(response, jwtService.generateToken(account));
      return ResponseEntity.ok(this.dtoMapper.map(account));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> logout(HttpServletResponse response) {
    Cookie cookie = new Cookie("token", "");
    cookie.setHttpOnly(true);
    cookie.setPath("/");
    cookie.setMaxAge(0);
    response.addCookie(cookie);
    return ResponseEntity.ok(Map.of("message", "Logged out"));
  }

  @Override
  public ResponseEntity<AccountDTO> me() {
    Authentication authentication =
        SecurityContextHolder.getContext().getAuthentication();
    Jwt jwt = (Jwt) authentication.getPrincipal();
    Long accountId = Long.valueOf(jwt.getSubject());
    return ResponseEntity
        .ok(this.dtoMapper.map(authService.getById(accountId)));
  }

  private void setJwtCookie(HttpServletResponse response, String token) {
    Cookie cookie = new Cookie("token", token);
    cookie.setHttpOnly(true);
    cookie.setPath("/");
    cookie.setMaxAge(86400);
    response.addCookie(cookie);
  }
}
