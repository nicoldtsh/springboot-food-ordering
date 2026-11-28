package com.bootcamp.food.project_food_ordering.dto.menu;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor 
public class MenuItemDTO {
  private Long menuItemId;
  private Long itemId;
  private String name;
  private String description;
  private Double price;
  private Integer quantity;
  private String category;
  private String imageUrl;
  private String temperature;
  
}