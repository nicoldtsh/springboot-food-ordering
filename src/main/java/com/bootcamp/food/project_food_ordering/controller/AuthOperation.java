package com.bootcamp.food.project_food_ordering.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.bootcamp.food.project_food_ordering.dto.account.AccountDTO;
import com.bootcamp.food.project_food_ordering.model.dto.LoginRequest;
import com.bootcamp.food.project_food_ordering.model.dto.RegisterRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RequestMapping ("/api/auth")
public interface AuthOperation {

  @PostMapping ("/register")
  ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request,
      HttpServletResponse response);

  @PostMapping ("/login")
  ResponseEntity<?> login(@Valid @RequestBody LoginRequest request,
      HttpServletResponse response);

  @PostMapping("/logout")
  ResponseEntity<?> logout(HttpServletResponse response);

  @GetMapping ("/me")
  ResponseEntity<AccountDTO> me();
}

