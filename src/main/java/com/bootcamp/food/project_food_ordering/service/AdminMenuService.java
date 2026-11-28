package com.bootcamp.food.project_food_ordering.service;

import java.util.List;
import com.bootcamp.food.project_food_ordering.dto.menu.AdminMenuDTO;
import com.bootcamp.food.project_food_ordering.dto.AdminItemDTO;
import com.bootcamp.food.project_food_ordering.model.dto.CreateItemRequest;
import com.bootcamp.food.project_food_ordering.model.dto.CreateMenuRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuItemsRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuStatusRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuTimeRequest;

public interface AdminMenuService {
  List<AdminItemDTO> listItems(Long operatorId);

  AdminItemDTO createItem(Long operatorId, CreateItemRequest request);

  List<AdminMenuDTO> listMenus(Long operatorId);

  AdminMenuDTO createMenu(Long operatorId, CreateMenuRequest request);

  AdminMenuDTO updateTime(Long operatorId, Long menuId,
      UpdateMenuTimeRequest request);

  AdminMenuDTO updateStatus(Long operatorId, Long menuId,
      UpdateMenuStatusRequest request);


  AdminMenuDTO updateItems(Long operatorId, Long menuId,
      UpdateMenuItemsRequest request);

}
