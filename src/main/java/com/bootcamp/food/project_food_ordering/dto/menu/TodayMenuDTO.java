package com.bootcamp.food.project_food_ordering.dto.menu;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor 
public class TodayMenuDTO {
  private Long menuId;
  private String name;
  private String day;
  private LocalDateTime startTime;
  private LocalDateTime endTime;

  @Setter
  private String message;

  @Setter 
  private boolean orderable;

  @Setter 
  private List<MenuItemDTO> dishes;
  
  @Setter 
  private List<MenuItemDTO> drinks;
}