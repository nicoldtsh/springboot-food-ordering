package com.bootcamp.food.project_food_ordering.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class LoginRequest {
  @NotBlank
  @Size(min = 8, max = 20)
  private String phone;

  @NotBlank
  private String password;
}
