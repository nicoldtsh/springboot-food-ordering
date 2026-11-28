package com.bootcamp.food.project_food_ordering.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateAccountRoleRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateAccountStatusRequest;
import jakarta.validation.Valid;

@RequestMapping ("/api/admin/accounts")
public interface AdminAccountOperation {

  @GetMapping 
  ResponseEntity<?> list();

  @PostMapping ("/{id}/role")
  ResponseEntity<?> updateRole(@PathVariable Long id,
      @Valid @RequestBody UpdateAccountRoleRequest request);

  @PostMapping("/{id}/status")
  ResponseEntity<?> updateStatus(@PathVariable Long id,
      @Valid @RequestBody UpdateAccountStatusRequest request);
}