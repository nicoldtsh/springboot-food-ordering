package com.bootcamp.food.project_food_ordering.dto;

import lombok.Builder;
import lombok.Getter;

@Getter 
@Builder 
public class AdminItemDTO {
  private Long id;
  private String name;
  private String description;
  private Double price;
  private String category;
  private Boolean isActive;
  private String temperature;
  private String imageUrl;
  
}
