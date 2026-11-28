package com.bootcamp.food.project_food_ordering.service;

import com.bootcamp.food.project_food_ordering.dto.wallet.WalletDTO;
import com.bootcamp.food.project_food_ordering.model.dto.TopUpRequest;

public interface WalletService {
  WalletDTO getWallet(Long accountId);

  WalletDTO topUp(Long accountId, TopUpRequest request);

  WalletDTO topUpFromStripe(Long accountId, String sessionId, Double amount);

  WalletDTO payOrder(Long accountId, Long orderId);
}
