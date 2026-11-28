package com.bootcamp.food.project_food_ordering.controller.impl;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import com.bootcamp.food.project_food_ordering.controller.WalletOperation;
import com.bootcamp.food.project_food_ordering.dto.wallet.WalletDTO;
import com.bootcamp.food.project_food_ordering.model.dto.StripeVerifyRequest;
import com.bootcamp.food.project_food_ordering.model.dto.TopUpRequest;
import com.bootcamp.food.project_food_ordering.service.StripeTopUpService;
import com.bootcamp.food.project_food_ordering.service.WalletService;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class WalletController implements WalletOperation {

  private final WalletService walletService;
    private final StripeTopUpService stripeTopUpService;


  @Override
  public ResponseEntity<WalletDTO> get() {
    return ResponseEntity.ok(walletService.getWallet(currentAccountId()));
  }

  @Override
  public ResponseEntity<?> topUp(TopUpRequest request) {
    try {
      return ResponseEntity.ok(walletService.topUp(currentAccountId(), request));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> pay(Long orderId) {
    try {
      return ResponseEntity.ok(walletService.payOrder(currentAccountId(), orderId));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

    @Override
  public ResponseEntity<?> createStripeSession(TopUpRequest request) {
    try {
      return ResponseEntity.ok(stripeTopUpService.createWalletTopUpSession(currentAccountId(), request.getAmount()));
    } catch (IllegalArgumentException | IllegalStateException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  @Override
  public ResponseEntity<?> verifyStripeSession(StripeVerifyRequest request) {
    try {
      return ResponseEntity.ok(stripeTopUpService.verifyAndTopUp(currentAccountId(), request.getSessionId()));
    } catch (IllegalArgumentException | IllegalStateException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }



  private Long currentAccountId() {
    Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    return Long.valueOf(jwt.getSubject());
  }
}
