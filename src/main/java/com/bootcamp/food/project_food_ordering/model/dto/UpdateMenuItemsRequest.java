package com.bootcamp.food.project_food_ordering.model.dto;

import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class UpdateMenuItemsRequest {
  @NotEmpty
  private List<Long> itemIds;
  private Integer quantity;
}  

