package com.bootcamp.food.project_food_ordering.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.bootcamp.food.project_food_ordering.dto.order.OrderSummaryDTO;
import com.bootcamp.food.project_food_ordering.model.dto.CheckoutRequest;
import jakarta.validation.Valid;

@RequestMapping("/api/orders")
public interface OrderOperation {
  @PostMapping("/checkout")
  ResponseEntity<?> checkout(@Valid @RequestBody CheckoutRequest request);


  @GetMapping
  ResponseEntity<List<OrderSummaryDTO>> myOrders();

  @GetMapping("/{orderNumber}")
  ResponseEntity<?> getMine(@PathVariable String orderNumber);

}

