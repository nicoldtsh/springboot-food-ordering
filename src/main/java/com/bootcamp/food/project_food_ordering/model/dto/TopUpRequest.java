package com.bootcamp.food.project_food_ordering.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class TopUpRequest {
  @NotNull 
  @Positive 
  private Double amount;
}
