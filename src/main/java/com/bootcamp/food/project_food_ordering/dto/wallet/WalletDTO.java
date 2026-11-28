package com.bootcamp.food.project_food_ordering.dto.wallet;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter 
@Builder 
public class WalletDTO {
  private Double balance;
  private List<WalletTxDTO> transactions;
}
