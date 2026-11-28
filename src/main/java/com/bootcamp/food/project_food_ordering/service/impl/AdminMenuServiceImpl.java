package com.bootcamp.food.project_food_ordering.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bootcamp.food.project_food_ordering.common.AccountConstants;
import com.bootcamp.food.project_food_ordering.common.MenuConstants;
import com.bootcamp.food.project_food_ordering.dto.AdminItemDTO;
import com.bootcamp.food.project_food_ordering.dto.menu.AdminMenuDTO;
import com.bootcamp.food.project_food_ordering.mapper.DTOMapper;
import com.bootcamp.food.project_food_ordering.mapper.EntityMapper;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.item.ItemCategoryEntity;
import com.bootcamp.food.project_food_ordering.entity.item.ItemEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuDayEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuStatusEntity;
import com.bootcamp.food.project_food_ordering.model.dto.CreateItemRequest;
import com.bootcamp.food.project_food_ordering.model.dto.CreateMenuRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuStatusRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuItemsRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateMenuTimeRequest;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRepository;
import com.bootcamp.food.project_food_ordering.repository.item.ItemCategoryRepository;
import com.bootcamp.food.project_food_ordering.repository.item.ItemRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuDayRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuItemRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuStatusRepository;
import com.bootcamp.food.project_food_ordering.service.AdminMenuService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminMenuServiceImpl implements AdminMenuService {

  private final AccountRepository accountRepository;
  private final ItemRepository itemRepository;
  private final ItemCategoryRepository itemCategoryRepository;
  private final MenuRepository menuRepository;
  private final MenuItemRepository menuItemRepository;
  private final MenuDayRepository menuDayRepository;
  private final MenuStatusRepository menuStatusRepository;
  private final DTOMapper dtoMapper;
  private final EntityMapper entityMapper;

  @Override
  @Transactional(readOnly = true)
  public List<AdminItemDTO> listItems(Long operatorId) {
    assertAdmin(operatorId);
    List<AdminItemDTO> result = new ArrayList<>();
    for (ItemEntity item : itemRepository.findAllByOrderByIdAsc()) {
      result.add(dtoMapper.map(item));
    }
    return result;
  }

  @Override
  @Transactional
  public AdminItemDTO createItem(Long operatorId, CreateItemRequest request) {
    AccountEntity admin = assertAdmin(operatorId);
    ItemCategoryEntity category =
        itemCategoryRepository.findByCategory(request.getCategory())
            .orElseThrow(() -> new IllegalArgumentException("分類不存在"));
    String temperature = resolveTemperature(request);
    ItemEntity item = itemRepository.save(entityMapper.mapItem(
        request.getName(), request.getDescription(), request.getPrice(), temperature,
        request.getImageUrl(), true, category, admin));
    return dtoMapper.map(item);
  }

  @Override
  @Transactional(readOnly = true)
  public List<AdminMenuDTO> listMenus(Long operatorId) {
    assertAdmin(operatorId);
    List<AdminMenuDTO> result = new ArrayList<>();
    for (MenuEntity menu : menuRepository.findAllByOrderByIdAsc()) {
      result.add(toMenuDto(menu));
    }
    return result;
  }

  @Override
  @Transactional
  public AdminMenuDTO createMenu(Long operatorId, CreateMenuRequest request) {
    AccountEntity admin = assertAdmin(operatorId);
    validateMenuWindow(request.getDay(), request.getStartTime(), request.getEndTime(), null);
    List<ItemEntity> items = loadItems(request.getItemIds());
    validateHasDishAndDrink(items);

    MenuDayEntity day = menuDayRepository.findByDay(request.getDay())
        .orElseThrow(() -> new IllegalArgumentException("星期不存在"));
    MenuStatusEntity draft =
        menuStatusRepository.findByStatus(MenuConstants.STATUS_DRAFT)
            .orElseThrow(() -> new IllegalStateException("缺少 DRAFT 狀態"));

    MenuEntity menu = menuRepository.save(entityMapper.mapMenu(
        request.getName(), request.getDescription(), request.getStartTime(), request.getEndTime(),
        LocalDateTime.now(), day, draft, admin));

    attachItems(menu, items, request.getQuantity());
    return toMenuDto(menu);
  }

  @Override
  @Transactional
  public AdminMenuDTO updateTime(Long operatorId, Long menuId,
      UpdateMenuTimeRequest request) {
    assertAdmin(operatorId);
    MenuEntity menu = getMenu(menuId);
    validateMenuWindow(menu.getMenuDayEntity().getDay(), request.getStartTime(), request.getEndTime(), menu.getId());
    menu.setStartTime(request.getStartTime());
    menu.setEndTime(request.getEndTime());
    menu.setUpdatedAt(LocalDateTime.now());
    return toMenuDto(menuRepository.save(menu));
  }

  @Override
  @Transactional
  public AdminMenuDTO updateStatus(Long operatorId, Long menuId,
      UpdateMenuStatusRequest request) {
    AccountEntity admin = assertAdmin(operatorId);
    MenuEntity menu = getMenu(menuId);
    MenuStatusEntity status =
        menuStatusRepository.findByStatus(request.getStatus())
            .orElseThrow(() -> new IllegalArgumentException("菜單狀態不存在"));

    if (MenuConstants.STATUS_AVAILABLE.equals(status.getStatus())) {
      List<ItemEntity> items = new ArrayList<>();
      for (MenuItemEntity line : menuItemRepository
          .findByMenuEntity_Id(menu.getId())) {
        items.add(line.getItemEntity());
      }
      validateHasDishAndDrink(items);
      unpublishOtherAvailableMenus(menu);
    }

    menu.setMenuStatusEntity(status);
    menu.setUpdatedAt(LocalDateTime.now());
    menu.setAccountEntity(admin);
    return toMenuDto(menuRepository.save(menu));
  }

  @Override
  @Transactional
  public AdminMenuDTO updateItems(Long operatorId, Long menuId, UpdateMenuItemsRequest request) {
    assertAdmin(operatorId);
    MenuEntity menu = getMenu(menuId);
    List<ItemEntity> items = loadItems(request.getItemIds());
    validateHasDishAndDrink(items);
    menuItemRepository.deleteByMenuEntity_Id(menu.getId());
    attachItems(menu, items, request.getQuantity());
    menu.setUpdatedAt(LocalDateTime.now());
    return toMenuDto(menuRepository.save(menu));
  }

  private AccountEntity assertAdmin(Long operatorId) {
    AccountEntity operator = accountRepository.findById(operatorId)
        .orElseThrow(() -> new IllegalArgumentException("帳號不存在"));
    if (!AccountConstants.ROLE_ADMIN
        .equals(operator.getAccountRoleEntity().getRole())) {
      throw new SecurityException("只有管理員可以管理菜單");
    }
    return operator;
  }

  private MenuEntity getMenu(Long menuId) {
    return menuRepository.findById(menuId)
        .orElseThrow(() -> new IllegalArgumentException("菜單不存在"));
  }

  private static final String[] WEEK = {
      "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"
  };

  private void validateMenuWindow(String day, LocalDateTime start, LocalDateTime end, Long excludeId) {
    if (start == null || end == null) {
      throw new IllegalArgumentException("請選擇開始和結束時間");
    }
    int dayIndex = indexOfDay(day);
    int endIndex = end.getDayOfWeek().getValue() - 1;
    int startIndex = start.getDayOfWeek().getValue() - 1;
    int previous = (dayIndex + 6) % 7;
    if (endIndex != dayIndex) {
      throw new IllegalArgumentException("結束時間必須和餐牌星期同一天");
    }
    if (startIndex != dayIndex && startIndex != previous) {
      throw new IllegalArgumentException("開始時間只可以是餐牌當日或前一日");
    }
    if (startIndex == dayIndex && !end.toLocalTime().isAfter(start.toLocalTime())) {
      throw new IllegalArgumentException("結束時間必須晚於開始時間");
    }
    for (MenuEntity other : menuRepository.findAll()) {
      if (excludeId != null && excludeId.equals(other.getId()) || other.getMenuDayEntity() == null) {
        continue;
      }
      String otherDay = other.getMenuDayEntity().getDay();
      if (WEEK[previous].equals(otherDay) && startIndex == previous
          && other.getEndTime() != null
          && start.toLocalTime().isBefore(other.getEndTime().toLocalTime())) {
        throw new IllegalArgumentException("開始時間不可和前一日餐牌重疊");
      }
      if (WEEK[(dayIndex + 1) % 7].equals(otherDay) && other.getStartTime() != null
          && other.getStartTime().getDayOfWeek().getValue() - 1 == dayIndex
          && other.getStartTime().toLocalTime().isBefore(end.toLocalTime())) {
        throw new IllegalArgumentException("結束時間不可和後一日餐牌重疊");
      }
    }
  }

  private int indexOfDay(String day) {
    for (int i = 0; i < WEEK.length; i++) {
      if (WEEK[i].equals(day)) {
        return i;
      }
    }
    throw new IllegalArgumentException("星期不存在");
  }

  private List<ItemEntity> loadItems(List<Long> itemIds) {
    List<ItemEntity> items = new ArrayList<>();
    for (Long id : itemIds) {
      items.add(itemRepository.findById(id)
          .orElseThrow(() -> new IllegalArgumentException("品項不存在: " + id)));
    }
    return items;
  }

  private void validateHasDishAndDrink(List<ItemEntity> items) {
    boolean hasDish = false;
    boolean hasDrink = false;
    for (ItemEntity item : items) {
      String category = item.getItemCategoryEntity().getCategory();
      if (MenuConstants.CATEGORY_MAIN.equals(category)) {
        hasDish = true;
      }
      if (MenuConstants.CATEGORY_DRINK.equals(category)) {
        hasDrink = true;
      }
    }
    if (!hasDish || !hasDrink) {
      throw new IllegalArgumentException("菜單必須包含至少 1 道主菜與 1 杯飲料");
    }
  }

  private void attachItems(MenuEntity menu, List<ItemEntity> items, Integer quantity) {
    int qty = quantity == null || quantity < 1 ? MenuConstants.DEFAULT_MENU_ITEM_QTY : quantity;
    for (ItemEntity item : items) {
      menuItemRepository.save(entityMapper.mapMenuItem(menu, item, qty));
    }
  }

  private void unpublishOtherAvailableMenus(MenuEntity current) {
    MenuStatusEntity draft = menuStatusRepository.findByStatus(MenuConstants.STATUS_DRAFT)
        .orElseThrow(() -> new IllegalStateException("缺少 DRAFT 狀態"));
    for (MenuEntity published : menuRepository.findByMenuStatusEntity_Status(MenuConstants.STATUS_AVAILABLE)) {
      if (published.getId().equals(current.getId())) {
        continue;
      }
      published.setMenuStatusEntity(draft);
      published.setUpdatedAt(LocalDateTime.now());
      menuRepository.save(published);
    }
  }

  private AdminMenuDTO toMenuDto(MenuEntity menu) {
    List<ItemEntity> items = new ArrayList<>();
    for (MenuItemEntity line : menuItemRepository.findByMenuEntity_Id(menu.getId())) {
      items.add(line.getItemEntity());
    }
    return dtoMapper.map(menu, items);
  }

  private String resolveTemperature(CreateItemRequest request) {
    String raw = request.getTemperature();
    String temperature = raw == null ? "" : raw.trim().toUpperCase();
    boolean isDrink = "DRINK".equals(request.getCategory());
    if (!isDrink) {
      if (!temperature.isEmpty()) {
        throw new IllegalArgumentException("主菜不能指定冷熱");
      }
      return null;
    }
    if (!temperature.equals("HOT") && !temperature.equals("COLD")) {
      throw new IllegalArgumentException("飲品必須指定 HOT 或 COLD");
    }
    return temperature;
  }
}
