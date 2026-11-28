package com.bootcamp.food.project_food_ordering.model.dto;

import java.time.LocalDateTime;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class CreateMenuRequest {
  @NotBlank 
  private String name;
  private String description;
  @NotBlank
  private String day;
  @NotNull 
  private LocalDateTime startTime;
  @NotNull
  private LocalDateTime endTime;
  @NotEmpty 
  private List<Long> itemIds;
    private Integer quantity;

}
