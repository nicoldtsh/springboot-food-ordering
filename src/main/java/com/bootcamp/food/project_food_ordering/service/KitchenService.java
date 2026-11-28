package com.bootcamp.food.project_food_ordering.service;

import java.util.List;
import com.bootcamp.food.project_food_ordering.dto.order.OrderSummaryDTO;

public interface KitchenService {
  List<OrderSummaryDTO> listBoard(Long operatorAccountId);
  OrderSummaryDTO advanceStatus(Long operatorAccountId, Long orderId, String requestedStatus);
}
