package com.bootcamp.food.project_food_ordering.dto.cart;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
  private boolean empty;
  private Long accountId;
  private Long menuId;
  private Long dishMenuItemId;
  private String dishName;
  private Double dishPrice;
  private Long drinkMenuItemId;
  private String drinkName;
  private Double drinkPrice;
  private Double total;

  @Builder.Default
  private List<CartSetDTO> sets = new ArrayList<>();

}
