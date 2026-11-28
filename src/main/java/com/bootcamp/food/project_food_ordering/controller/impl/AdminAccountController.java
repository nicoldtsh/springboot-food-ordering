package com.bootcamp.food.project_food_ordering.controller.impl;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import com.bootcamp.food.project_food_ordering.controller.AdminAccountOperation;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateAccountRoleRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateAccountStatusRequest;
import com.bootcamp.food.project_food_ordering.service.AdminAccountService;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class AdminAccountController implements AdminAccountOperation {

  private final AdminAccountService adminAccountService;

  @Override
  public ResponseEntity<?> list() {
    try {
      return ResponseEntity.ok(adminAccountService.listAccounts(currentAccountId()));
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> updateRole(Long id, UpdateAccountRoleRequest request) {
    try {
      return ResponseEntity.ok(
          adminAccountService.updateRole(currentAccountId(), id, request));
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> updateStatus(Long id, UpdateAccountStatusRequest request) {
    try {
      return ResponseEntity.ok(
          adminAccountService.updateStatus(currentAccountId(), id, request));
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  private Long currentAccountId() {
    Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    return Long.valueOf(jwt.getSubject());
  }
}
