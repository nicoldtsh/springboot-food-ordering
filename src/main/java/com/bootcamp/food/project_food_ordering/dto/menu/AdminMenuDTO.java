package com.bootcamp.food.project_food_ordering.dto.menu;

import java.time.LocalDateTime;
import java.util.List;
import com.bootcamp.food.project_food_ordering.dto.AdminItemDTO;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminMenuDTO {
  private Long id;
  private String name;
  private String description;
  private String day;
  private String status;
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private List<AdminItemDTO> items;
}
