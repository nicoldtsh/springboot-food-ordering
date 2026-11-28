package com.bootcamp.food.project_food_ordering.controller.impl;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import com.bootcamp.food.project_food_ordering.controller.KitchenOperation;
import com.bootcamp.food.project_food_ordering.dto.UpdateOrderStatusRequest;
import com.bootcamp.food.project_food_ordering.service.KitchenService;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class KitchenController implements KitchenOperation {
  private final KitchenService kitchenService;

  @Override
  public ResponseEntity<?> board() {
    try {
      return ResponseEntity.ok(kitchenService.listBoard(currentAccountId()));
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN)
          .body(Map.of("error", e.getMessage()));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> updateStatus(Long orderId, UpdateOrderStatusRequest request) {
    try {
      return ResponseEntity.ok(
          kitchenService.advanceStatus(currentAccountId(), orderId, request.getStatus()));
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN)
          .body(Map.of("error", e.getMessage()));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  private Long currentAccountId() {
    Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    return Long.valueOf(jwt.getSubject());
  }
}
