package com.bootcamp.food.project_food_ordering.dto.wallet;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter 
@Builder 
public class WalletTxDTO {
  private String transactionNo;
  private String type;
  private Double amount;
  private String referenceNo;
  private Long orderId;
  private LocalDateTime createdAt;
  private List<TxSetDTO> sets;
}
