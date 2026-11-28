package com.bootcamp.food.project_food_ordering.dto.order;

import java.time.LocalDateTime;
import java.util.List;
import com.bootcamp.food.project_food_ordering.dto.wallet.TxSetDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Builder 
public class OrderSummaryDTO {
  private Long orderId;
  private String orderNumber;
  private String status;
  private String paymentStatus;
  private String dishName;
  @Setter 
  private String nextStatus;
  private Double dishPrice;
  private String drinkName;
  private Double drinkPrice;
  private Double total;
  private String pickupType;
  private LocalDateTime createdAt;
  private List<TxSetDTO> sets;
}

