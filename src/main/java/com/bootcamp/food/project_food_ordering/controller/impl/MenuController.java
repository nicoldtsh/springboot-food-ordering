package com.bootcamp.food.project_food_ordering.controller.impl;

import org.springframework.web.bind.annotation.RestController;
import com.bootcamp.food.project_food_ordering.controller.MenuOperation;
import com.bootcamp.food.project_food_ordering.dto.menu.TodayMenuDTO;
import com.bootcamp.food.project_food_ordering.service.MenuService;
import lombok.RequiredArgsConstructor;

@RestController  
@RequiredArgsConstructor 
public class MenuController implements MenuOperation {
  private final MenuService menuService;

  @Override
  public TodayMenuDTO today() {
    return this.menuService.getTodayMenu();
  }
}
