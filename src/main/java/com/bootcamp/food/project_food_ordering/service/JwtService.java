package com.bootcamp.food.project_food_ordering.service;

import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;

public interface JwtService {
  String generateToken(AccountEntity account);
}