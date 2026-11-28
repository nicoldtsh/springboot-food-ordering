package com.bootcamp.food.project_food_ordering.service.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bootcamp.food.project_food_ordering.dto.menu.MenuItemDTO;
import com.bootcamp.food.project_food_ordering.dto.menu.TodayMenuDTO;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;
import com.bootcamp.food.project_food_ordering.mapper.DTOMapper;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuItemRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuRepository;
import com.bootcamp.food.project_food_ordering.service.MenuService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {
  private final MenuRepository menuRepository;
  private final MenuItemRepository menuItemRepository;
  private final DTOMapper dtoMapper;

  @Override
  @Transactional(readOnly = true)
  public TodayMenuDTO getTodayMenu() {
    String today = LocalDate.now().getDayOfWeek().name();

    Optional<MenuEntity> menuEntityOptional = this.menuRepository
        .findByMenuDayEntity_DayAndMenuStatusEntity_Status(today, "AVAILABLE");

    if (menuEntityOptional.isEmpty()) {
      return dtoMapper.emptyTodayMenu("今日沒有已發佈的菜單");
    }

    MenuEntity menuEntity = menuEntityOptional.get();

    List<MenuItemEntity> items =
        this.menuItemRepository.findByMenuEntity_Id(menuEntity.getId());
    List<MenuItemDTO> dishes = new ArrayList<>();
    List<MenuItemDTO> drinks = new ArrayList<>();

    for (MenuItemEntity item : items) {

      String category =
          item.getItemEntity().getItemCategoryEntity().getCategory();
      if (category.equals("MAIN_COURSE")) {
        dishes.add(this.dtoMapper.map(item));
      } else if (category.equals("DRINK")) {
        drinks.add(this.dtoMapper.map(item));
      }
    }

    TodayMenuDTO todayMenuDTO = this.dtoMapper.map(menuEntity);
    todayMenuDTO.setOrderable(true);
    todayMenuDTO.setDishes(dishes);
    todayMenuDTO.setDrinks(drinks);

    if (!isOpenNow(menuEntity, LocalDateTime.now())) {
      todayMenuDTO.setMessage("現在不是點餐時段");
      todayMenuDTO.setOrderable(false);
    }

    return todayMenuDTO;

  }

  private boolean isOpenNow(MenuEntity menu, LocalDateTime now) {
    if (menu.getStartTime() == null || menu.getEndTime() == null
        || menu.getMenuDayEntity() == null) {
      return false;
    }
    DayOfWeek today = now.getDayOfWeek();
    DayOfWeek menuDay = DayOfWeek.valueOf(menu.getMenuDayEntity().getDay());
    DayOfWeek startDay = menu.getStartTime().getDayOfWeek();
    LocalTime nowTime = now.toLocalTime();
    LocalTime startTime = menu.getStartTime().toLocalTime();
    LocalTime endTime = menu.getEndTime().toLocalTime();
    if (startDay == menuDay) {
      return today == menuDay && !nowTime.isBefore(startTime)
          && nowTime.isBefore(endTime);
    }
    if (today == startDay) {
      return !nowTime.isBefore(startTime);
    }
    return today == menuDay && nowTime.isBefore(endTime);
  }
}
