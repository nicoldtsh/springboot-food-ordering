package com.bootcamp.food.project_food_ordering.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class UpdateOrderStatusRequest {
  @NotBlank 
  private String status;
}
