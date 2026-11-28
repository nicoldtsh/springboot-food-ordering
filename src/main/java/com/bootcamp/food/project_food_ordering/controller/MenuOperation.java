package com.bootcamp.food.project_food_ordering.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.bootcamp.food.project_food_ordering.dto.menu.TodayMenuDTO;

@RequestMapping(value = "/api/menus")
public interface MenuOperation {
  @GetMapping(value = "/today")
  TodayMenuDTO today();
}
