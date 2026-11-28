package com.bootcamp.food.project_food_ordering.controller.impl;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import com.bootcamp.food.project_food_ordering.controller.OrderOperation;
import com.bootcamp.food.project_food_ordering.dto.order.OrderSummaryDTO;
import com.bootcamp.food.project_food_ordering.model.dto.CheckoutRequest;
import com.bootcamp.food.project_food_ordering.service.OrderService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class OrderController implements OrderOperation {

  private final OrderService orderService;

  @Override
  public ResponseEntity<?> checkout(CheckoutRequest request) {
    try {
      return ResponseEntity.ok(orderService.checkout(currentAccountId(), request.getPickupType()));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  private Long currentAccountId() {
    Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication()
        .getPrincipal();
    return Long.valueOf(jwt.getSubject());
  }

  @Override
  public ResponseEntity<?> getMine(String orderNumber) {
    try {
      return ResponseEntity.ok(orderService.getMine(currentAccountId(), orderNumber));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<List<OrderSummaryDTO>> myOrders() {
    return ResponseEntity.ok(orderService.listMine(currentAccountId()));
  }
}
