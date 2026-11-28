package com.bootcamp.food.project_food_ordering.dto.wallet;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TxSetDTO {
  private String dishName;
  private Double dishPrice;
  private String drinkName;
  private Double drinkPrice;
}