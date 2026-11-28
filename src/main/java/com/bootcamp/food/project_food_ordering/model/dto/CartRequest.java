package com.bootcamp.food.project_food_ordering.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class CartRequest {

  @NotNull 
  private Long menuId;

  @NotNull
  private Long dishMenuItemId;
  
  @NotNull
  private Long drinkMenuItemId;
}
