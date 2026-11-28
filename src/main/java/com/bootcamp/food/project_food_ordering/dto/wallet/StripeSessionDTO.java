package com.bootcamp.food.project_food_ordering.dto.wallet;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StripeSessionDTO {
  private String sessionId;
  private String url;
}
