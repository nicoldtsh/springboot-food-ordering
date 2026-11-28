package com.bootcamp.food.project_food_ordering.controller.impl;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import com.bootcamp.food.project_food_ordering.controller.CartOperation;
import com.bootcamp.food.project_food_ordering.dto.cart.CartDTO;
import com.bootcamp.food.project_food_ordering.model.dto.SaveCartRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateCartDrinkRequest;
import com.bootcamp.food.project_food_ordering.service.CartService;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class CartController implements CartOperation {

  private final CartService cartService;

  @Override
  public ResponseEntity<?> save(SaveCartRequest request) {
    try {
      return ResponseEntity.ok(cartService.save(currentAccountId(), request));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<CartDTO> get() {
    return ResponseEntity.ok(cartService.get(currentAccountId()));
  }

  @Override
  public ResponseEntity<Void> clear() {
    cartService.clear(currentAccountId());
    return ResponseEntity.noContent().build();
  }

    @Override
  public ResponseEntity<?> duplicate(String setId) {
    try {
      return ResponseEntity.ok(cartService.duplicate(currentAccountId(), setId));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> deleteSet(String setId) {
    try {
      return ResponseEntity.ok(cartService.deleteSet(currentAccountId(), setId));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> updateDrink(String setId, UpdateCartDrinkRequest request) {
    try {
      return ResponseEntity.ok(cartService.updateDrink(currentAccountId(), setId, request));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }



  private Long currentAccountId() {
    Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    return Long.valueOf(jwt.getSubject());
  }
}
