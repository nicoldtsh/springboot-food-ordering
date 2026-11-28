package com.bootcamp.food.project_food_ordering.mapper;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import com.bootcamp.food.project_food_ordering.common.OrderConstants;
import com.bootcamp.food.project_food_ordering.dto.AdminItemDTO;
import com.bootcamp.food.project_food_ordering.dto.account.AccountDTO;
import com.bootcamp.food.project_food_ordering.dto.cart.CartDTO;
import com.bootcamp.food.project_food_ordering.dto.cart.CartSetDTO;
import com.bootcamp.food.project_food_ordering.dto.menu.AdminMenuDTO;
import com.bootcamp.food.project_food_ordering.dto.menu.MenuItemDTO;
import com.bootcamp.food.project_food_ordering.dto.menu.TodayMenuDTO;
import com.bootcamp.food.project_food_ordering.dto.order.OrderSummaryDTO;
import com.bootcamp.food.project_food_ordering.dto.wallet.StripeSessionDTO;
import com.bootcamp.food.project_food_ordering.dto.wallet.TxSetDTO;
import com.bootcamp.food.project_food_ordering.dto.wallet.WalletDTO;
import com.bootcamp.food.project_food_ordering.dto.wallet.WalletTxDTO;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.item.ItemEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderItemEntity;
import com.bootcamp.food.project_food_ordering.entity.wallet.WalletTransactionEntity;

@Component
public class DTOMapper {

  public AccountDTO map(AccountEntity entity) {
    return AccountDTO.builder()
        .id(entity.getId())
        .phone(entity.getPhone())
        .role(entity.getAccountRoleEntity().getRole())
        .status(entity.getAccountStatusEntity().getStatus())
        .build();
  }

  public MenuItemDTO map(MenuItemEntity entity) {
    ItemEntity item = entity.getItemEntity();
    return MenuItemDTO.builder()
        .menuItemId(entity.getId())
        .itemId(item.getId())
        .name(item.getName())
        .description(item.getDescription())
        .price(item.getPrice())
        .imageUrl(item.getImageUrl())
        .temperature(item.getTemperature())
        .quantity(entity.getQuantity())
        .category(item.getItemCategoryEntity().getCategory())
        .build();
  }

  public TodayMenuDTO emptyTodayMenu(String message) {
    return TodayMenuDTO.builder()
        .message(message)
        .drinks(List.of())
        .dishes(List.of())
        .orderable(false)
        .build();
  }

  public StripeSessionDTO mapSession(String sessionId, String url) {
    return StripeSessionDTO.builder().sessionId(sessionId).url(url).build();
  }

  public TodayMenuDTO map(MenuEntity entity) {
    return TodayMenuDTO.builder()
        .menuId(entity.getId())
        .name(entity.getName())
        .day(entity.getMenuDayEntity().getDay())
        .startTime(entity.getStartTime())
        .endTime(entity.getEndTime())
        .build();
  }

  public AdminItemDTO map(ItemEntity item) {
    return AdminItemDTO.builder()
        .id(item.getId())
        .name(item.getName())
        .description(item.getDescription())
        .price(item.getPrice())
        .category(item.getItemCategoryEntity().getCategory())
        .imageUrl(item.getImageUrl())
        .temperature(item.getTemperature())
        .isActive(item.getIsActive())
        .build();
  }

  public AdminMenuDTO map(MenuEntity menu, List<ItemEntity> items) {
    List<AdminItemDTO> itemDtos = new ArrayList<>();
    for (ItemEntity item : items) {
      itemDtos.add(map(item));
    }
    return AdminMenuDTO.builder()
        .id(menu.getId())
        .name(menu.getName())
        .description(menu.getDescription())
        .day(menu.getMenuDayEntity().getDay())
        .status(menu.getMenuStatusEntity().getStatus())
        .startTime(menu.getStartTime())
        .endTime(menu.getEndTime())
        .items(itemDtos)
        .build();
  }

  public CartDTO map(Long accountId, Long menuId, MenuItemEntity dish, MenuItemEntity drink) {
    return CartDTO.builder()
        .accountId(accountId)
        .menuId(menuId)
        .dishMenuItemId(dish.getId())
        .dishName(dish.getItemEntity().getName())
        .dishPrice(dish.getItemEntity().getPrice())
        .drinkMenuItemId(drink.getId())
        .drinkName(drink.getItemEntity().getName())
        .drinkPrice(drink.getItemEntity().getPrice())
        .total(dish.getItemEntity().getPrice() + drink.getItemEntity().getPrice())
        .build();
  }

  public CartDTO emptyCart(Long accountId) {
    return CartDTO.builder().empty(true).accountId(accountId).build();
  }

  public CartSetDTO copySet(CartSetDTO source, String setId) {
    return CartSetDTO.builder()
        .setId(setId)
        .menuId(source.getMenuId())
        .dishMenuItemId(source.getDishMenuItemId())
        .dishName(source.getDishName())
        .dishPrice(source.getDishPrice())
        .dishImageUrl(source.getDishImageUrl())
        .drinkMenuItemId(source.getDrinkMenuItemId())
        .drinkName(source.getDrinkName())
        .drinkPrice(source.getDrinkPrice())
        .drinkImageUrl(source.getDrinkImageUrl())
        .total(source.getTotal())
        .build();
  }

  public CartSetDTO mapLegacySet(CartDTO cart, String setId) {
    return CartSetDTO.builder()
        .setId(setId)
        .menuId(cart.getMenuId())
        .dishMenuItemId(cart.getDishMenuItemId())
        .dishName(cart.getDishName())
        .dishPrice(cart.getDishPrice())
        .drinkMenuItemId(cart.getDrinkMenuItemId())
        .drinkName(cart.getDrinkName())
        .drinkPrice(cart.getDrinkPrice())
        .total(cart.getTotal())
        .build();
  }

  public CartSetDTO mapSet(String setId, Long menuId, MenuItemEntity dish, MenuItemEntity drink) {
    return CartSetDTO.builder()
        .setId(setId)
        .menuId(menuId)
        .dishMenuItemId(dish.getId())
        .dishName(dish.getItemEntity().getName())
        .dishPrice(dish.getItemEntity().getPrice())
        .dishImageUrl(dish.getItemEntity().getImageUrl())
        .drinkMenuItemId(drink.getId())
        .drinkName(drink.getItemEntity().getName())
        .drinkPrice(drink.getItemEntity().getPrice())
        .drinkImageUrl(drink.getItemEntity().getImageUrl())
        .total(dish.getItemEntity().getPrice() + drink.getItemEntity().getPrice())
        .build();
  }

  public OrderSummaryDTO map(OrderEntity order, List<OrderItemEntity> lines) {
    OrderItemEntity first = lineAt(lines, 0);
    OrderItemEntity second = lineAt(lines, 1);
    String status = order.getOrderStatusEntity().getStatus();
    return OrderSummaryDTO.builder()
        .orderId(order.getId())
        .orderNumber(order.getOrderNumber())
        .status(status)
        .paymentStatus(order.getOrderPaymentStatusEntity().getStatus())
        .dishName(nameOf(first))
        .dishPrice(priceOf(first))
        .drinkName(nameOf(second))
        .drinkPrice(priceOf(second))
        .total(sum(lines))
        .nextStatus(OrderConstants.nextStatus(status))
        .pickupType(order.getOrderPickupTypeEntity() == null
            ? null
            : order.getOrderPickupTypeEntity().getType())
        .createdAt(order.getCreatedAt())
        .sets(setsOf(lines))
        .build();
  }

  public WalletDTO mapWallet(Double balance, List<WalletTxDTO> transactions) {
    return WalletDTO.builder().balance(balance).transactions(transactions).build();
  }

  public WalletDTO map(Double balance, List<WalletTransactionEntity> transactions) {
    List<WalletTxDTO> rows = new ArrayList<>();
    for (WalletTransactionEntity tx : transactions) {
      rows.add(map(tx));
    }
    return WalletDTO.builder().balance(balance).transactions(rows).build();
  }

  public WalletTxDTO map(WalletTransactionEntity tx) {
    Long orderId = tx.getOrderEntity() == null ? null : tx.getOrderEntity().getId();
    return WalletTxDTO.builder()
        .transactionNo(tx.getTransactionNo())
        .type(tx.getWalletTransactionTypeEntity().getType())
        .amount(tx.getAmount())
        .referenceNo(tx.getReferenceNo())
        .orderId(orderId)
        .createdAt(tx.getCreatedAt())
        .sets(List.of())
        .build();
  }

  public WalletTxDTO map(WalletTransactionEntity tx, List<OrderItemEntity> lines) {
    Long orderId = tx.getOrderEntity() == null ? null : tx.getOrderEntity().getId();
    return WalletTxDTO.builder()
        .transactionNo(tx.getTransactionNo())
        .type(tx.getWalletTransactionTypeEntity().getType())
        .amount(tx.getAmount())
        .referenceNo(tx.getReferenceNo())
        .orderId(orderId)
        .createdAt(tx.getCreatedAt())
        .sets(setsOf(lines))
        .build();
  }

  private List<TxSetDTO> setsOf(List<OrderItemEntity> lines) {
    List<TxSetDTO> sets = new ArrayList<>();
    if (lines == null) {
      return sets;
    }
    for (int i = 0; i < lines.size(); i += 2) {
      OrderItemEntity dish = lines.get(i);
      OrderItemEntity drink = i + 1 < lines.size() ? lines.get(i + 1) : null;
      sets.add(TxSetDTO.builder()
          .dishName(nameOf(dish))
          .dishPrice(priceOf(dish))
          .drinkName(nameOf(drink))
          .drinkPrice(priceOf(drink))
          .build());
    }
    return sets;
  }

  private OrderItemEntity lineAt(List<OrderItemEntity> lines, int index) {
    if (lines == null || lines.size() <= index) {
      return null;
    }
    return lines.get(index);
  }

  private String nameOf(OrderItemEntity line) {
    return line == null ? null : line.getItemNameSnapshot();
  }

  private Double priceOf(OrderItemEntity line) {
    return line == null ? null : line.getUnitPriceSnapshot();
  }

  private Double sum(List<OrderItemEntity> lines) {
    double total = 0;
    if (lines == null) {
      return total;
    }
    for (OrderItemEntity line : lines) {
      if (line.getUnitPriceSnapshot() != null && line.getQuantity() != null) {
        total += line.getUnitPriceSnapshot() * line.getQuantity();
      }
    }
    return total;
  }
}
