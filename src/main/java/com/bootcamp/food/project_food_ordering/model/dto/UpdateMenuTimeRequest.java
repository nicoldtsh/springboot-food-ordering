package com.bootcamp.food.project_food_ordering.model.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class UpdateMenuTimeRequest {
  @NotNull 
  private LocalDateTime startTime;
  @NotNull
  private LocalDateTime endTime;
}