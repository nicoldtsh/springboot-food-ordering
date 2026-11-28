package com.bootcamp.food.project_food_ordering.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.bootcamp.food.project_food_ordering.dto.wallet.WalletDTO;
import com.bootcamp.food.project_food_ordering.model.dto.StripeVerifyRequest;
import com.bootcamp.food.project_food_ordering.model.dto.TopUpRequest;
import jakarta.validation.Valid;

@RequestMapping("/api/wallet")
public interface WalletOperation {

  @GetMapping
  ResponseEntity<WalletDTO> get();

  @PostMapping("/top-up")
  ResponseEntity<?> topUp(@Valid @RequestBody TopUpRequest request);

  @PostMapping("/pay/{orderId}")
  ResponseEntity<?> pay(@PathVariable Long orderId);

  @PostMapping("/stripe/session")
  ResponseEntity<?> createStripeSession(
      @Valid @RequestBody TopUpRequest request);

  @PostMapping("/stripe/verify")
  ResponseEntity<?> verifyStripeSession(
      @Valid @RequestBody StripeVerifyRequest request);
}
