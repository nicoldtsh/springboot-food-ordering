package com.bootcamp.food.project_food_ordering.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequest {
  @NotBlank
  private String pickupType;
}

