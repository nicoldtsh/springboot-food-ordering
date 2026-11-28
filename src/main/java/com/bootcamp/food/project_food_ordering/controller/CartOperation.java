package com.bootcamp.food.project_food_ordering.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.bootcamp.food.project_food_ordering.dto.cart.CartDTO;
import com.bootcamp.food.project_food_ordering.model.dto.SaveCartRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateCartDrinkRequest;
import jakarta.validation.Valid;

@RequestMapping ("/api/cart")
public interface CartOperation {

  @PutMapping 
  ResponseEntity<?> save(@Valid @RequestBody SaveCartRequest request);

  @GetMapping 
  ResponseEntity<CartDTO> get();

  @DeleteMapping 
  ResponseEntity<Void> clear();


  @PostMapping("/sets/{setId}/duplicate")
  ResponseEntity<?> duplicate(@PathVariable String setId);

  @DeleteMapping("/sets/{setId}")
  ResponseEntity<?> deleteSet(@PathVariable String setId);

  @PutMapping("/sets/{setId}/drink")
  ResponseEntity<?> updateDrink(@PathVariable String setId,
      @Valid @RequestBody UpdateCartDrinkRequest request);

}
