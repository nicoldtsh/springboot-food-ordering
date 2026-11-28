package com.bootcamp.food.project_food_ordering.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bootcamp.food.project_food_ordering.common.OrderConstants;
import com.bootcamp.food.project_food_ordering.dto.cart.CartDTO;
import com.bootcamp.food.project_food_ordering.dto.cart.CartSetDTO;
import com.bootcamp.food.project_food_ordering.dto.order.OrderSummaryDTO;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPickupTypeEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderItemEntity;
import com.bootcamp.food.project_food_ordering.mapper.DTOMapper;
import com.bootcamp.food.project_food_ordering.mapper.EntityMapper;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuItemRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderItemRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderPaymentMethodRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderPaymentStatusRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderPickupTypeRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderStatusLogRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderStatusRepository;
import com.bootcamp.food.project_food_ordering.service.CartService;
import com.bootcamp.food.project_food_ordering.service.OrderService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter DAY_FORMAT =
            DateTimeFormatter.BASIC_ISO_DATE;
    private static final int DAILY_SEQ_WIDTH = 4;

    private final CartService cartService;
    private final AccountRepository accountRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final OrderPaymentStatusRepository orderPaymentStatusRepository;
    private final OrderPaymentMethodRepository orderPaymentMethodRepository;
    private final OrderPickupTypeRepository orderPickupTypeRepository;
    private final OrderStatusLogRepository orderStatusLogRepository;
    private final MenuItemRepository menuItemRepository;
    private final DTOMapper dtoMapper;
    private final EntityMapper entityMapper;



    @Override
    @Transactional
    public OrderSummaryDTO checkout(Long accountId, String pickupType) {
        CartDTO cart = cartService.get(accountId);
        validateCartNotEmpty(cart);

        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("帳號不存在"));

        OrderEntity order = orderRepository.save(buildPendingOrder(account, pickupType));
        OrderItemEntity dishLine = null;
        OrderItemEntity drinkLine = null;
        if (cart.getSets() != null && !cart.getSets().isEmpty()) {
            for (CartSetDTO set : cart.getSets()) {
                OrderItemEntity dish = saveLine(order, set.getDishMenuItemId(),
                        set.getDishName(), set.getDishPrice());
                OrderItemEntity drink = saveLine(order, set.getDrinkMenuItemId(),
                        set.getDrinkName(), set.getDrinkPrice());
                if (dishLine == null) {
                    dishLine = dish;
                    drinkLine = drink;
                }
            }
        } else {
            dishLine = saveLine(order, cart.getDishMenuItemId(),
                    cart.getDishName(), cart.getDishPrice());
            drinkLine = saveLine(order, cart.getDrinkMenuItemId(),
                    cart.getDrinkName(), cart.getDrinkPrice());
        }
        writeCreatedLog(order, account);
        return toSummaryFromOrder(order);
    }

    private void validateCartNotEmpty(CartDTO cart) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("購物車是空的");
        }
    }

    private OrderEntity buildPendingOrder(AccountEntity account, String pickupType) {
        LocalDateTime now = LocalDateTime.now();
        return entityMapper.mapPendingOrder(account, nextOrderNumber(now), now,
                orderPaymentMethodRepository
                        .findByPaymentType(OrderConstants.PAYMENT_METHOD_WALLET)
                        .orElseThrow(() -> new IllegalStateException("缺少 WALLET 付款方式")),
                orderStatusRepository.findByStatus(OrderConstants.STATUS_PAYMENT_UNPAID)
                        .orElseThrow(() -> new IllegalStateException("缺少 PAYMENT_UNPAID 狀態")),
                orderPaymentStatusRepository.findByStatus(OrderConstants.STATUS_PAYMENT_UNPAID)
                        .orElseThrow(() -> new IllegalStateException("缺少 UNPAID 狀態")),
                requirePickupType(pickupType));
    }


    private OrderPickupTypeEntity requirePickupType(String pickupType) {
        if (!OrderConstants.PICKUP_DINE_IN.equals(pickupType)
                && !OrderConstants.PICKUP_TAKEAWAY.equals(pickupType)) {
            throw new IllegalArgumentException("請選擇堂食或外賣");
        }
        return orderPickupTypeRepository.findByType(pickupType)
                .orElseThrow(() -> new IllegalArgumentException("取餐方式不存在"));
    }

    private String nextOrderNumber(LocalDateTime now) {
        LocalDate day = now.toLocalDate();
        long seq = orderRepository.countByCreatedAtBetween(day.atStartOfDay(),
                day.plusDays(1).atStartOfDay()) + 1;
        String seqText = String.format("%0" + DAILY_SEQ_WIDTH + "d", seq);
        return OrderConstants.ORDER_NUMBER_PREFIX + day.format(DAY_FORMAT) + "-"
                + seqText;
    }

    private OrderItemEntity saveLine(OrderEntity order, Long menuItemId,
            String nameSnapshot, Double priceSnapshot) {
        MenuItemEntity menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new IllegalArgumentException("品項不存在"));
        return orderItemRepository.save(entityMapper.mapOrderLine(order, menuItem,
                nameSnapshot, priceSnapshot, OrderConstants.ORDER_ITEM_QUANTITY));
    }

    private void writeCreatedLog(OrderEntity order, AccountEntity account) {
        orderStatusLogRepository.save(
                entityMapper.mapOrderLog(order, account, LocalDateTime.now()));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderSummaryDTO getMine(Long accountId, String orderNumber) {
        OrderEntity order = orderRepository.findByOrderNumberAndAccountEntity_Id(orderNumber, accountId)
                .orElseThrow(() -> new IllegalArgumentException("訂單不存在"));
        return toSummaryFromOrder(order);
    }

    @Override
    public List<OrderSummaryDTO> listMine(Long accountId) {
        List<OrderEntity> orders = orderRepository
                .findByAccountEntity_IdOrderByCreatedAtDesc(accountId);
        List<OrderSummaryDTO> result = new ArrayList<>();
        for (OrderEntity order : orders) {
            result.add(toSummaryFromOrder(order));
        }
        return result;
    }

    private OrderSummaryDTO toSummaryFromOrder(OrderEntity order) {
        List<OrderItemEntity> lines = orderItemRepository.findByOrderEntity_Id(order.getId());
        return dtoMapper.map(order, lines);
    }
}
