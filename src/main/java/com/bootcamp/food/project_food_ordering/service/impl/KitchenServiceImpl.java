package com.bootcamp.food.project_food_ordering.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bootcamp.food.project_food_ordering.common.OrderConstants;
import com.bootcamp.food.project_food_ordering.common.WalletConstants;
import com.bootcamp.food.project_food_ordering.dto.order.OrderSummaryDTO;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderItemEntity;
import com.bootcamp.food.project_food_ordering.mapper.DTOMapper;
import com.bootcamp.food.project_food_ordering.mapper.EntityMapper;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderItemRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderStatusLogRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderStatusRepository;
import com.bootcamp.food.project_food_ordering.service.KitchenService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KitchenServiceImpl implements KitchenService {

  private static final List<String> HIDDEN_STATUSES =
      List.of(OrderConstants.STATUS_CANCEL, OrderConstants.STATUS_REFUNDED);

  // 注入 OrderRepository, OrderStatusRepository, OrderStatusLogRepository,
  // AccountRepository, 以及你組 OrderSummaryDTO 的方式
  private final OrderRepository orderRepository;
  private final OrderItemRepository orderItemRepository;
  private final OrderStatusRepository orderStatusRepository;
  private final OrderStatusLogRepository orderStatusLogRepository;
  private final AccountRepository accountRepository;
  private final DTOMapper dtoMapper;
  private final EntityMapper entityMapper;

  @Override
  @Transactional(readOnly = true)
  public List<OrderSummaryDTO> listBoard(Long operatorAccountId) {
    assertKitchen(operatorAccountId);
    List<OrderEntity> orders = orderRepository
        .findKitchenBoardOrders(WalletConstants.PAYMENT_PAID, HIDDEN_STATUSES);
    List<OrderSummaryDTO> result = new ArrayList<>();
    for (OrderEntity order : orders) {
      result.add(toBoardRow(order));
    }
    return result;
  }

  @Override
  @Transactional
  public OrderSummaryDTO advanceStatus(Long operatorAccountId, Long orderId,
      String requestedStatus) {
    AccountEntity operator = assertKitchen(operatorAccountId);
    OrderEntity order = orderRepository.findById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("訂單不存在"));

    String paymentStatus = order.getOrderPaymentStatusEntity().getStatus();
    if (!WalletConstants.PAYMENT_PAID.equals(paymentStatus)) {
      throw new IllegalArgumentException("未付款訂單不能進入廚房流程");
    }

    String current = order.getOrderStatusEntity().getStatus();
    String expected = OrderConstants.nextStatus(current);
    if (expected == null || !expected.equals(requestedStatus)) {
      throw new IllegalArgumentException(
          "不能從 " + current + " 改成 " + requestedStatus);
    }

    order.setOrderStatusEntity(orderStatusRepository.findByStatus(expected)
        .orElseThrow(() -> new IllegalStateException("缺少狀態 " + expected)));
    orderRepository.save(order);
    writeLog(order, operator);
    return toBoardRow(order);
  }

  private AccountEntity assertKitchen(Long accountId) {
    AccountEntity account = accountRepository.findById(accountId)
        .orElseThrow(() -> new IllegalArgumentException("帳號不存在"));
    String role = account.getAccountRoleEntity().getRole();
    boolean allowed = OrderConstants.ROLE_KITCHEN.equals(role)
        || OrderConstants.ROLE_ADMIN.equals(role);
    if (!allowed) {
      throw new SecurityException("只有廚房或管理員可以操作");
    }
    return account;
  }

  private OrderSummaryDTO toBoardRow(OrderEntity order) {
    List<OrderItemEntity> lines =
        orderItemRepository.findByOrderEntity_Id(order.getId());
    return dtoMapper.map(order, lines);
  }

  private void writeLog(OrderEntity order, AccountEntity operator) {
    orderStatusLogRepository.save(
        entityMapper.mapOrderLog(order, operator, LocalDateTime.now()));
  }
}
