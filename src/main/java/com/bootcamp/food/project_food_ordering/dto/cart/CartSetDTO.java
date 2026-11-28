package com.bootcamp.food.project_food_ordering.dto.cart;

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
public class CartSetDTO {
  private String setId;
  private Long menuId;
  private Long dishMenuItemId;
  private String dishName;
  private Double dishPrice;
  private String dishImageUrl;
  private Long drinkMenuItemId;
  private String drinkName;
  private Double drinkPrice;
  private String drinkImageUrl;
  private Double total;
}
