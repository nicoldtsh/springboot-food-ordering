package com.bootcamp.food.project_food_ordering.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.bootcamp.food.project_food_ordering.dto.UpdateOrderStatusRequest;
import jakarta.validation.Valid;

@RequestMapping ("/api/kitchen/orders")
public interface KitchenOperation {

  @GetMapping 
  ResponseEntity<?> board();

  @PostMapping ("/{orderId}/status")
  ResponseEntity<?> updateStatus(@PathVariable Long orderId,
      @Valid @RequestBody UpdateOrderStatusRequest request);
}
