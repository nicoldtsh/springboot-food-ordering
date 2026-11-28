package com.bootcamp.food.project_food_ordering.service;

import com.bootcamp.food.project_food_ordering.dto.wallet.StripeSessionDTO;
import com.bootcamp.food.project_food_ordering.dto.wallet.WalletDTO;

public interface StripeTopUpService {
  StripeSessionDTO createWalletTopUpSession(Long accountId, Double amount);
  WalletDTO verifyAndTopUp(Long accountId, String sessionId);
}
