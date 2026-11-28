package com.bootcamp.food.project_food_ordering.service;

import com.bootcamp.food.project_food_ordering.dto.cart.CartDTO;
import com.bootcamp.food.project_food_ordering.model.dto.SaveCartRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateCartDrinkRequest;

public interface CartService {
    CartDTO save(Long accountId, SaveCartRequest request);
  CartDTO get(Long accountId);
  void clear(Long accountId);
  CartDTO duplicate(Long accountId, String setId);
  CartDTO deleteSet(Long accountId, String setId);
  CartDTO updateDrink(Long accountId, String setId, UpdateCartDrinkRequest request);
}
