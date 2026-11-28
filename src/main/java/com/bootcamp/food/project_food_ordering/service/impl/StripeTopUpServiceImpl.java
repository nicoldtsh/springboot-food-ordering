package com.bootcamp.food.project_food_ordering.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.bootcamp.food.project_food_ordering.dto.wallet.StripeSessionDTO;
import com.bootcamp.food.project_food_ordering.dto.wallet.WalletDTO;
import com.bootcamp.food.project_food_ordering.service.StripeTopUpService;
import com.bootcamp.food.project_food_ordering.service.WalletService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;


@Service 
@RequiredArgsConstructor 
public class StripeTopUpServiceImpl implements StripeTopUpService {
  private final WalletService walletService;

  @Value ("${stripe.secret-key:}")
  private String stripeSecretKey;

  @Value("${stripe.success-url:}")
  private String successUrl;

  @Value("${stripe.cancel-url:}")
  private String cancelUrl;

  @PostConstruct 
  public void init() {
    if (!stripeSecretKey.isBlank()) {
      Stripe.apiKey = stripeSecretKey;
    }
  }

  @Override
  public StripeSessionDTO createWalletTopUpSession(Long accountId, Double amount) {
    requireStripeConfigured();
    long cents = BigDecimal.valueOf(amount).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValue();
    if (cents <= 0) {
      throw new IllegalArgumentException("增值金額必須大於 0");
    }
    try {
      SessionCreateParams params = SessionCreateParams.builder()
          .setMode(SessionCreateParams.Mode.PAYMENT)
          .setSuccessUrl(successUrl)
          .setCancelUrl(cancelUrl)
          .addLineItem(SessionCreateParams.LineItem.builder()
              .setQuantity(1L)
              .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                  .setCurrency("hkd")
                  .setUnitAmount(cents)
                  .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                      .setName("錢包增值")
                      .build())
                  .build())
              .build())
          .putMetadata("accountId", String.valueOf(accountId))
          .putMetadata("amount", String.valueOf(amount))
          .build();
      Session session = Session.create(params);
      return StripeSessionDTO.builder().sessionId(session.getId()).url(session.getUrl()).build();
    } catch (StripeException e) {
      throw new IllegalArgumentException("建立 Stripe 付款失敗");
    }
  }

  @Override
  public WalletDTO verifyAndTopUp(Long accountId, String sessionId) {
    requireStripeConfigured();
    try {
      Session session = Session.retrieve(sessionId);
      if (!"paid".equals(session.getPaymentStatus())) {
        throw new IllegalArgumentException("Stripe 付款尚未完成");
      }
      String owner = session.getMetadata().get("accountId");
      if (!String.valueOf(accountId).equals(owner)) {
        throw new IllegalArgumentException("這筆付款不屬於目前帳號");
      }
      Long amountTotal = session.getAmountTotal();
      if (amountTotal == null || amountTotal <= 0) {
        throw new IllegalArgumentException("Stripe 沒有回傳有效金額");
      }
      Double amount = BigDecimal.valueOf(amountTotal).movePointLeft(2).doubleValue();
      return walletService.topUpFromStripe(accountId, sessionId, amount);
    } catch (StripeException e) {
      throw new IllegalArgumentException("無法核對 Stripe 付款");
    }
  }

  private void requireStripeConfigured() {
    if (stripeSecretKey.isBlank()) {
      throw new IllegalStateException("尚未設定 STRIPE_SECRET_KEY");
    }
  }
}
