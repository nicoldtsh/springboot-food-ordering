package com.bootcamp.food.project_food_ordering.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateItemRequest {
  @NotBlank
  private String name;
  private String description;
  @NotNull
  @Positive
  private Double price;
  @NotBlank
  private String category;
  private String temperature;
  private String imageUrl;

}
