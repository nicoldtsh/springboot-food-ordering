package com.bootcamp.food.project_food_ordering.service;

import java.util.List;
import com.bootcamp.food.project_food_ordering.dto.order.OrderSummaryDTO;

public interface OrderService {
    OrderSummaryDTO checkout(Long accountId, String pickupType);


  List<OrderSummaryDTO> listMine(Long accountId);
    OrderSummaryDTO getMine(Long accountId, String orderNumber);
}
