package com.bootcamp.food.project_food_ordering.mapper;

import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.bootcamp.food.project_food_ordering.entity.account.AccountProfileEntity;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.item.ItemEntity;
import com.bootcamp.food.project_food_ordering.entity.item.ItemCategoryEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuDayEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuStatusEntity;
import com.bootcamp.food.project_food_ordering.entity.account.AccountStatusLogEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderItemEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPaymentMethodEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPaymentStatusEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPickupTypeEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderStatusEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderStatusLogEntity;
import com.bootcamp.food.project_food_ordering.entity.wallet.WalletTransactionEntity;
import com.bootcamp.food.project_food_ordering.entity.wallet.WalletTransactionTypeEntity;
import com.bootcamp.food.project_food_ordering.model.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EntityMapper {

  private final PasswordEncoder passwordEncoder;

  public AccountProfileEntity mapProfile(AccountEntity account, String fname, String lname) {
    return AccountProfileEntity.builder()
        .accountEntity(account)
        .fname(fname)
        .lname(lname)
        .build();
  }

  public ItemEntity mapItem(String name, String description, Double price, String temperature,
      String imageUrl, boolean isActive, ItemCategoryEntity category, AccountEntity admin) {
    return ItemEntity.builder()
        .name(name)
        .description(description)
        .price(price)
        .temperature(temperature)
        .imageUrl(imageUrl)
        .isActive(isActive)
        .itemCategoryEntity(category)
        .accountEntity(admin)
        .build();
  }

  public MenuEntity mapMenu(String name, String description, LocalDateTime startTime,
      LocalDateTime endTime, LocalDateTime updatedAt, MenuDayEntity day,
      MenuStatusEntity status, AccountEntity admin) {
    return MenuEntity.builder()
        .name(name)
        .description(description)
        .startTime(startTime)
        .endTime(endTime)
        .updatedAt(updatedAt)
        .menuDayEntity(day)
        .menuStatusEntity(status)
        .accountEntity(admin)
        .build();
  }

  public MenuItemEntity mapMenuItem(MenuEntity menu, ItemEntity item, Integer quantity) {
    return MenuItemEntity.builder()
        .quantity(quantity)
        .menuEntity(menu)
        .itemEntity(item)
        .build();
  }

  public AccountEntity map(RegisterRequest request) {
    return AccountEntity.builder()
        .phone(request.getPhone())
        .password(passwordEncoder.encode(request.getPassword()))
        .build();
  }

  public AccountStatusLogEntity mapStatusLog(AccountEntity target, AccountEntity operator,
      String reason, LocalDateTime createdAt) {
    return AccountStatusLogEntity.builder()
        .reason(reason)
        .createdAt(createdAt)
        .accountEntity(target)
        .byAccountEntity(operator)
        .build();
  }

  public OrderEntity mapPendingOrder(AccountEntity account, String orderNumber,
      LocalDateTime createdAt, OrderPaymentMethodEntity paymentMethod,
      OrderStatusEntity status, OrderPaymentStatusEntity paymentStatus,
      OrderPickupTypeEntity pickupType) {
    return OrderEntity.builder()
        .orderNumber(orderNumber)
        .createdAt(createdAt)
        .accountEntity(account)
        .orderPaymentMethodEntity(paymentMethod)
        .orderStatusEntity(status)
        .orderPaymentStatusEntity(paymentStatus)
        .orderPickupTypeEntity(pickupType)
        .build();
  }

  public OrderItemEntity mapOrderLine(OrderEntity order, MenuItemEntity menuItem,
      String nameSnapshot, Double priceSnapshot, Integer quantity) {
    return OrderItemEntity.builder()
        .itemNameSnapshot(nameSnapshot)
        .unitPriceSnapshot(priceSnapshot)
        .quantity(quantity)
        .menuItemEntity(menuItem)
        .orderEntity(order)
        .build();
  }

  public OrderStatusLogEntity mapOrderLog(OrderEntity order, AccountEntity account,
      LocalDateTime createdAt) {
    return OrderStatusLogEntity.builder()
        .createdAt(createdAt)
        .orderEntity(order)
        .accountEntity(account)
        .build();
  }

  public WalletTransactionEntity mapWalletTx(AccountEntity account, String transactionNo,
      Double amount, String referenceNo, LocalDateTime createdAt,
      WalletTransactionTypeEntity type, OrderEntity order) {
    return WalletTransactionEntity.builder()
        .transactionNo(transactionNo)
        .amount(amount)
        .referenceNo(referenceNo)
        .createdAt(createdAt)
        .accountEntity(account)
        .walletTransactionTypeEntity(type)
        .orderEntity(order)
        .build();
  }
}
