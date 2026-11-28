package com.bootcamp.food.project_food_ordering.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import com.bootcamp.food.project_food_ordering.model.dto.CreateItemRequest;
import com.bootcamp.food.project_food_ordering.model.dto.CreateMenuRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuItemsRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuStatusRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuTimeRequest;
import jakarta.validation.Valid;

@RequestMapping ("/api/admin")
public interface AdminMenuOperation {

  @GetMapping ("/items")
  ResponseEntity<?> listItems();

  @PostMapping ("/items")
  ResponseEntity<?> createItem(@Valid @RequestBody CreateItemRequest request);

  @PostMapping("/items/image")
  ResponseEntity<?> uploadItemImage(@RequestParam("file") MultipartFile file);

  @GetMapping("/menus")
  ResponseEntity<?> listMenus();

  @PostMapping("/menus")
  ResponseEntity<?> createMenu(@Valid @RequestBody CreateMenuRequest request);

  @PostMapping("/menus/{id}/time")
  ResponseEntity<?> updateTime(@PathVariable Long id,
      @Valid @RequestBody UpdateMenuTimeRequest request);

@PostMapping("/menus/{id}/status")
  ResponseEntity<?> updateStatus(@PathVariable Long id,
      @Valid @RequestBody UpdateMenuStatusRequest request);

  @PostMapping("/menus/{id}/items")
  ResponseEntity<?> updateItems(@PathVariable Long id,
      @Valid @RequestBody UpdateMenuItemsRequest request);
}


