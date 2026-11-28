package com.bootcamp.food.project_food_ordering.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bootcamp.food.project_food_ordering.common.OrderConstants;
import com.bootcamp.food.project_food_ordering.common.WalletConstants;
import com.bootcamp.food.project_food_ordering.dto.wallet.WalletDTO;
import com.bootcamp.food.project_food_ordering.dto.wallet.WalletTxDTO;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderItemEntity;
import com.bootcamp.food.project_food_ordering.entity.wallet.WalletTransactionEntity;
import com.bootcamp.food.project_food_ordering.entity.wallet.WalletTransactionTypeEntity;
import com.bootcamp.food.project_food_ordering.model.dto.TopUpRequest;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderItemRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderPaymentStatusRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderStatusRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderRepository;
import com.bootcamp.food.project_food_ordering.repository.wallet.WalletTransactionRepository;
import com.bootcamp.food.project_food_ordering.repository.wallet.WalletTransactionTypeRepository;
import com.bootcamp.food.project_food_ordering.mapper.DTOMapper;
import com.bootcamp.food.project_food_ordering.mapper.EntityMapper;
import com.bootcamp.food.project_food_ordering.service.CartService;
import com.bootcamp.food.project_food_ordering.service.WalletService;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class WalletServiceImpl implements WalletService {

  private final AccountRepository accountRepository;
  private final WalletTransactionRepository walletTransactionRepository;
  private final WalletTransactionTypeRepository walletTransactionTypeRepository;
  private final OrderRepository orderRepository;
  private final OrderItemRepository orderItemRepository;
  private final OrderPaymentStatusRepository orderPaymentStatusRepository;
  private final OrderStatusRepository orderStatusRepository;
  private final CartService cartService;
  private final DTOMapper dtoMapper;
  private final EntityMapper entityMapper;

  @Override
  @Transactional (readOnly = true)
  public WalletDTO getWallet(Long accountId) {
    return buildWalletDto(accountId);
  }

  @Override
  @Transactional
  public WalletDTO topUp(Long accountId, TopUpRequest request) {
    Double amount = request.getAmount();
    validatePositiveAmount(amount);
    AccountEntity account = getAccount(accountId);
    saveTx(account, WalletConstants.TYPE_TOP_UP, amount, "TOP_UP", null);
    return buildWalletDto(accountId);
  }

  @Override
  @Transactional
  public WalletDTO topUpFromStripe(Long accountId, String sessionId, Double amount) {
    if (walletTransactionRepository.existsByReferenceNo(sessionId)) {
      return buildWalletDto(accountId);
    }
    validatePositiveAmount(amount);
    AccountEntity account = getAccount(accountId);
    saveTx(account, WalletConstants.TYPE_TOP_UP, amount, sessionId, null);
    return buildWalletDto(accountId);
  }

  @Override
  @Transactional
  public WalletDTO payOrder(Long accountId, Long orderId) {
    AccountEntity account = getAccount(accountId);
    OrderEntity order = orderRepository.findByIdAndAccountEntity_Id(orderId, accountId)
        .orElseThrow(() -> new IllegalArgumentException("訂單不存在"));

    String paymentStatus = order.getOrderPaymentStatusEntity().getStatus();
    if (!WalletConstants.PAYMENT_UNPAID.equals(paymentStatus)) {
      throw new IllegalArgumentException("此單不是待付款狀態");
    }

    Double total = sumOrderTotal(order.getId());
    Double balance = calculateBalance(accountId);
    if (balance < total) {
      throw new IllegalArgumentException("餘額不足");
    }

    saveTx(account, WalletConstants.TYPE_PAY, total, order.getOrderNumber(), order);
    order.setOrderPaymentStatusEntity(orderPaymentStatusRepository
        .findByStatus(WalletConstants.PAYMENT_PAID)
        .orElseThrow(() -> new IllegalStateException("缺少 PAID 狀態")));
    order.setOrderStatusEntity(orderStatusRepository
        .findByStatus(OrderConstants.STATUS_PENDING)
        .orElseThrow(() -> new IllegalStateException("缺少 PENDING 狀態")));
    orderRepository.save(order);
    cartService.clear(accountId);
    return buildWalletDto(accountId);
  }

  private void validatePositiveAmount(Double amount) {
    if (amount == null || amount <= 0) {
      throw new IllegalArgumentException("金額必須大於 0");
    }
  }

  private AccountEntity getAccount(Long accountId) {
    return accountRepository.findById(accountId)
        .orElseThrow(() -> new IllegalArgumentException("帳號不存在"));
  }

  private Double sumOrderTotal(Long orderId) {
    List<OrderItemEntity> lines = orderItemRepository.findByOrderEntity_Id(orderId);
    double sum = 0;
    for (OrderItemEntity line : lines) {
      double unit = line.getUnitPriceSnapshot() == null ? 0 : line.getUnitPriceSnapshot();
      int qty = line.getQuantity() == null ? 0 : line.getQuantity();
      sum += unit * qty;
    }
    return sum;
  }

  private Double calculateBalance(Long accountId) {
    List<WalletTransactionEntity> txs =
        walletTransactionRepository.findByAccountEntity_IdOrderByCreatedAtDesc(accountId);
    double balance = 0;
    for (WalletTransactionEntity tx : txs) {
      String type = tx.getWalletTransactionTypeEntity().getType();
      double amount = tx.getAmount() == null ? 0 : tx.getAmount();
      if (WalletConstants.TYPE_TOP_UP.equals(type)
          || WalletConstants.TYPE_REFUND.equals(type)) {
        balance += amount;
      } else if (WalletConstants.TYPE_PAY.equals(type)) {
        balance -= amount;
      }
    }
    return balance;
  }

  private WalletTransactionEntity saveTx(AccountEntity account, String typeName,
      Double amount, String referenceNo, OrderEntity order) {
    WalletTransactionTypeEntity type = walletTransactionTypeRepository.findByType(typeName)
        .orElseThrow(() -> new IllegalStateException("缺少交易類型 " + typeName));
    LocalDateTime now = LocalDateTime.now();
    return walletTransactionRepository.save(entityMapper.mapWalletTx(
        account, nextTxNo(now), amount, referenceNo, now, type, order));
  }

  private String nextTxNo(LocalDateTime now) {
    LocalDate day = now.toLocalDate();
    long seq = walletTransactionRepository.countByCreatedAtBetween(
        day.atStartOfDay(), day.plusDays(1).atStartOfDay()) + 1;
    String seqText = String.format("%0" + WalletConstants.DAILY_SEQ_WIDTH + "d", seq);
    return WalletConstants.TX_PREFIX + day.format(WalletConstants.DAY_FORMAT) + "-" + seqText;
  }

  private WalletDTO buildWalletDto(Long accountId) {
    List<WalletTransactionEntity> txs =
        walletTransactionRepository.findByAccountEntity_IdOrderByCreatedAtDesc(accountId);
    List<WalletTxDTO> rows = new ArrayList<>();
    for (WalletTransactionEntity tx : txs) {
      List<OrderItemEntity> lines = List.of();
      if (tx.getOrderEntity() != null) {
        lines = orderItemRepository.findByOrderEntity_Id(tx.getOrderEntity().getId());
      }
      rows.add(dtoMapper.map(tx, lines));
    }
    return dtoMapper.mapWallet(calculateBalance(accountId), rows);
  }
}