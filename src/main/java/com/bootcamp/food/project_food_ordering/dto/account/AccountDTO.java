package com.bootcamp.food.project_food_ordering.dto.account;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AccountDTO {
  private Long id;
  private String phone;
  private String role;
  private String status;
}
