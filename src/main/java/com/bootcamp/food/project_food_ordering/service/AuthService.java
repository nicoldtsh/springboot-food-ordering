package com.bootcamp.food.project_food_ordering.service;

import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.model.dto.LoginRequest;
import com.bootcamp.food.project_food_ordering.model.dto.RegisterRequest;

public interface AuthService {
  AccountEntity register(RegisterRequest request);
  AccountEntity login(LoginRequest request);
  AccountEntity getById(Long id);
}
