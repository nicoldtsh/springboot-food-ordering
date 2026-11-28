package com.bootcamp.food.project_food_ordering.service.impl;

import java.time.Duration;
import java.util.ArrayList;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bootcamp.food.project_food_ordering.dto.cart.CartDTO;
import com.bootcamp.food.project_food_ordering.dto.cart.CartSetDTO;
import com.bootcamp.food.project_food_ordering.dto.menu.TodayMenuDTO;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;
import com.bootcamp.food.project_food_ordering.mapper.DTOMapper;
import com.bootcamp.food.project_food_ordering.model.dto.SaveCartRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateCartDrinkRequest;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuItemRepository;
import com.bootcamp.food.project_food_ordering.service.CartService;
import com.bootcamp.food.project_food_ordering.service.MenuService;


@Service
public class CartServiceImpl implements CartService {

  private static final String CART_KEY_PREFIX = "cart:";
  private static final Duration CART_TTL = Duration.ofHours(2);
  private static final String CATEGORY_MAIN = "MAIN_COURSE";
  private static final String CATEGORY_DRINK = "DRINK";

  private final RedisTemplate<String, CartDTO> cartRedisTemplate;
  private final MenuService menuService;
  private final MenuItemRepository menuItemRepository;
  private final DTOMapper dtoMapper;

  public CartServiceImpl(
      @Qualifier("cartRedisTemplate") RedisTemplate<String, CartDTO> cartRedisTemplate,
      MenuService menuService, MenuItemRepository menuItemRepository,
      DTOMapper dtoMapper) {
    this.cartRedisTemplate = cartRedisTemplate;
    this.menuService = menuService;
    this.menuItemRepository = menuItemRepository;
    this.dtoMapper = dtoMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public CartDTO save(Long accountId, SaveCartRequest request) {
    TodayMenuDTO todayMenu = menuService.getTodayMenu();
    validateOrderable(todayMenu);
    validateSameMenu(todayMenu, request.getMenuId());

    MenuItemEntity dish = getMenuItem(request.getDishMenuItemId());
    MenuItemEntity drink = getMenuItem(request.getDrinkMenuItemId());
    validateBelongsToMenu(dish, request.getMenuId());
    validateBelongsToMenu(drink, request.getMenuId());
    validateCategory(dish, CATEGORY_MAIN);
    validateCategory(drink, CATEGORY_DRINK);


    CartDTO cart = loadOrEmpty(accountId);
    if (cart.getSets() == null) {
      cart.setSets(new ArrayList<>());
    }
    cart.getSets().add(toSet(request.getMenuId(), dish, drink));
    return store(accountId, cart);

  }

  @Override
  public CartDTO get(Long accountId) {
    CartDTO cart = cartRedisTemplate.opsForValue().get(cartKey(accountId));
    if (cart == null) {
      return emptyCart(accountId);
    }
    ensureSets(cart);

    return cart;
  }

  @Override
  public void clear(Long accountId) {
    cartRedisTemplate.delete(cartKey(accountId));
  }

  @Override
  public CartDTO duplicate(Long accountId, String setId) {
    CartDTO cart = requireCart(accountId);
    CartSetDTO source = findSet(cart, setId);
    CartSetDTO copy = dtoMapper.copySet(source, newSetId());
    cart.getSets().add(copy);
    return store(accountId, cart);
  }

  @Override
  public CartDTO deleteSet(Long accountId, String setId) {
    CartDTO cart = requireCart(accountId);
    boolean removed =
        cart.getSets().removeIf(set -> setId.equals(set.getSetId()));
    if (!removed) {
      throw new IllegalArgumentException("找不到這一套餐");
    }
    if (cart.getSets().isEmpty()) {
      clear(accountId);
      return emptyCart(accountId);
    }
    return store(accountId, cart);
  }

  @Override
  @Transactional(readOnly = true)
  public CartDTO updateDrink(Long accountId, String setId,
      UpdateCartDrinkRequest request) {
    CartDTO cart = requireCart(accountId);
    CartSetDTO set = findSet(cart, setId);
    TodayMenuDTO todayMenu = menuService.getTodayMenu();
    validateOrderable(todayMenu);
    validateSameMenu(todayMenu, set.getMenuId());
    MenuItemEntity drink = getMenuItem(request.getDrinkMenuItemId());
    validateBelongsToMenu(drink, set.getMenuId());
    validateCategory(drink, CATEGORY_DRINK);
    set.setDrinkMenuItemId(drink.getId());
    set.setDrinkName(drink.getItemEntity().getName());
    set.setDrinkPrice(drink.getItemEntity().getPrice());
    set.setDrinkImageUrl(drink.getItemEntity().getImageUrl());
    set.setTotal(set.getDishPrice() + drink.getItemEntity().getPrice());
    return store(accountId, cart);
  }

  private CartDTO loadOrEmpty(Long accountId) {
    CartDTO cart = cartRedisTemplate.opsForValue().get(cartKey(accountId));
    if (cart == null) {
      return emptyCart(accountId);
    }
    ensureSets(cart);
    return cart;
  }

  private CartDTO requireCart(Long accountId) {
    CartDTO cart = loadOrEmpty(accountId);
    if (cart.isEmpty() || cart.getSets().isEmpty()) {
      throw new IllegalArgumentException("購物車是空的");
    }
    return cart;
  }

  private CartSetDTO findSet(CartDTO cart, String setId) {
    return cart.getSets().stream().filter(set -> setId.equals(set.getSetId()))
        .findFirst().orElseThrow(() -> new IllegalArgumentException("找不到這一套餐"));
  }

  private CartDTO store(Long accountId, CartDTO cart) {
    syncSummary(accountId, cart);
    cartRedisTemplate.opsForValue().set(cartKey(accountId), cart, CART_TTL);
    return cart;
  }

  private void syncSummary(Long accountId, CartDTO cart) {
    cart.setAccountId(accountId);
    cart.setEmpty(cart.getSets() == null || cart.getSets().isEmpty());
    if (cart.isEmpty()) {
      return;
    }
    CartSetDTO first = cart.getSets().get(0);
    cart.setMenuId(first.getMenuId());
    cart.setDishMenuItemId(first.getDishMenuItemId());
    cart.setDishName(first.getDishName());
    cart.setDishPrice(first.getDishPrice());
    cart.setDrinkMenuItemId(first.getDrinkMenuItemId());
    cart.setDrinkName(first.getDrinkName());
    cart.setDrinkPrice(first.getDrinkPrice());
    double total = 0;
    for (CartSetDTO set : cart.getSets()) {
      total += set.getTotal();
    }
    cart.setTotal(total);
  }

  private void ensureSets(CartDTO cart) {
    if (cart.getSets() == null) {
      cart.setSets(new ArrayList<>());
    }
    if (cart.getSets().isEmpty() && cart.getDishMenuItemId() != null) {
      cart.getSets().add(dtoMapper.mapLegacySet(cart, newSetId()));
    }
  }

  private CartSetDTO toSet(Long menuId, MenuItemEntity dish, MenuItemEntity drink) {
    return dtoMapper.mapSet(newSetId(), menuId, dish, drink);
  }

  private String newSetId() {
    return UUID.randomUUID().toString();
  }



  private String cartKey(Long accountId) {
    return CART_KEY_PREFIX + accountId;
  }

  private void validateOrderable(TodayMenuDTO todayMenu) {
    if (!todayMenu.isOrderable()) {
      throw new IllegalArgumentException(
          todayMenu.getMessage() != null ? todayMenu.getMessage() : "現在不能點餐");
    }
  }

  private void validateSameMenu(TodayMenuDTO todayMenu, Long menuId) {
    if (todayMenu.getMenuId() == null
        || !todayMenu.getMenuId().equals(menuId)) {
      throw new IllegalArgumentException("菜單已更換，請重新選擇");
    }
  }

  private MenuItemEntity getMenuItem(Long menuItemId) {
    return menuItemRepository.findById(menuItemId)
        .orElseThrow(() -> new IllegalArgumentException("品項不存在"));
  }

  private void validateBelongsToMenu(MenuItemEntity menuItem, Long menuId) {
    if (!menuItem.getMenuEntity().getId().equals(menuId)) {
      throw new IllegalArgumentException("品項不屬於此菜單");
    }
  }

  private void validateCategory(MenuItemEntity menuItem, String expected) {
    String actual =
        menuItem.getItemEntity().getItemCategoryEntity().getCategory();
    if (!expected.equals(actual)) {
      throw new IllegalArgumentException("必須選擇 1 道主菜與 1 杯飲料");
    }
  }



  private CartDTO emptyCart(Long accountId) {
    return dtoMapper.emptyCart(accountId);
  }
}

