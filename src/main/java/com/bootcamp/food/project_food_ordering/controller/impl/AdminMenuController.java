package com.bootcamp.food.project_food_ordering.controller.impl;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.bootcamp.food.project_food_ordering.controller.AdminMenuOperation;
import com.bootcamp.food.project_food_ordering.model.dto.CreateItemRequest;
import com.bootcamp.food.project_food_ordering.model.dto.CreateMenuRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuItemsRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuStatusRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuTimeRequest;
import com.bootcamp.food.project_food_ordering.service.AdminMenuService;
import com.bootcamp.food.project_food_ordering.service.ImageStorageService;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class AdminMenuController implements AdminMenuOperation {

  private final AdminMenuService adminMenuService;
    private final ImageStorageService imageStorageService;

      @Override
  public ResponseEntity<?> uploadItemImage(MultipartFile file) {
    try {
      return ResponseEntity.ok(Map.of("imageUrl", imageStorageService.storeItemImage(file)));
    } catch (IllegalArgumentException | IllegalStateException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

    @Override
  public ResponseEntity<?> updateItems(Long id, UpdateMenuItemsRequest request) {
    return wrap(() -> adminMenuService.updateItems(currentAccountId(), id, request));
  }





  @Override
  public ResponseEntity<?> listItems() {
    return wrap(() -> adminMenuService.listItems(currentAccountId()));
  }

  @Override
  public ResponseEntity<?> createItem(CreateItemRequest request) {
    return wrap(() -> adminMenuService.createItem(currentAccountId(), request));
  }

  @Override
  public ResponseEntity<?> listMenus() {
    return wrap(() -> adminMenuService.listMenus(currentAccountId()));
  }

  @Override
  public ResponseEntity<?> createMenu(CreateMenuRequest request) {
    return wrap(() -> adminMenuService.createMenu(currentAccountId(), request));
  }

  @Override
  public ResponseEntity<?> updateTime(Long id, UpdateMenuTimeRequest request) {
    return wrap(() -> adminMenuService.updateTime(currentAccountId(), id, request));
  }

  @Override
  public ResponseEntity<?> updateStatus(Long id, UpdateMenuStatusRequest request) {
    return wrap(() -> adminMenuService.updateStatus(currentAccountId(), id, request));
  }

  private ResponseEntity<?> wrap(SupplierWithError<?> action) {
    try {
      return ResponseEntity.ok(action.get());
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }

  private Long currentAccountId() {
    Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    return Long.valueOf(jwt.getSubject());
  }

  @FunctionalInterface
  private interface SupplierWithError<T> {
    T get();
  }
}