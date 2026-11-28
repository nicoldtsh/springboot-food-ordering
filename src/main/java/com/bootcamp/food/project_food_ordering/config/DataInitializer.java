package com.bootcamp.food.project_food_ordering.config;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.account.AccountRoleEntity;
import com.bootcamp.food.project_food_ordering.entity.account.AccountStatusEntity;
import com.bootcamp.food.project_food_ordering.entity.item.ItemCategoryEntity;
import com.bootcamp.food.project_food_ordering.entity.item.ItemEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuDayEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuStatusEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPaymentMethodEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPaymentStatusEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPickupTypeEntity;
import com.bootcamp.food.project_food_ordering.entity.order.OrderStatusEntity;
import com.bootcamp.food.project_food_ordering.entity.wallet.WalletTransactionTypeEntity;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRepository;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRoleRepository;
import com.bootcamp.food.project_food_ordering.repository.account.AccountStatusRepository;
import com.bootcamp.food.project_food_ordering.repository.item.ItemCategoryRepository;
import com.bootcamp.food.project_food_ordering.repository.item.ItemRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuDayRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuItemRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuRepository;
import com.bootcamp.food.project_food_ordering.repository.menu.MenuStatusRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderPaymentMethodRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderPaymentStatusRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderPickupTypeRepository;
import com.bootcamp.food.project_food_ordering.repository.order.OrderStatusRepository;
import com.bootcamp.food.project_food_ordering.repository.wallet.WalletTransactionTypeRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
  // Config
  private final PasswordEncoder passwordEncoder;

  // Account
  private final AccountRoleRepository accountRoleRepository;
  private final AccountStatusRepository accountStatusRepository;
  private final AccountRepository accountRepository;

  // Item
  private final ItemCategoryRepository itemCategoryRepository;
  private final ItemRepository itemRepository;

  // Menu
  private final MenuStatusRepository menuStatusRepository;
  private final MenuDayRepository menuDayRepository;
  private final MenuRepository menuRepository;
  private final MenuItemRepository menuItemRepository;

  // Order
  private final OrderStatusRepository orderStatusRepository;
  private final OrderPaymentMethodRepository orderPaymentMethodRepository;
  private final OrderPaymentStatusRepository orderPaymentStatusRepository;
  private final OrderPickupTypeRepository orderPickupTypeRepository;

  // Wallet
  private final WalletTransactionTypeRepository walletTransactionTypeRepository;

  @Override
  public void run(String... args) throws Exception {
    // this.walletTransactionTypeRepository.deleteAll();

    // this.orderPickupTypeRepository.deleteAll();
    // this.orderStatusRepository.deleteAll();
    // this.orderPaymentMethodRepository.deleteAll();
    // this.orderPaymentStatusRepository.deleteAll();

    // this.menuRepository.deleteAll();
    // this.menuItemRepository.deleteAll();
    // this.menuStatusRepository.deleteAll();
    // this.menuDayRepository.deleteAll();

    // this.itemRepository.deleteAll();
    // this.itemCategoryRepository.deleteAll();

    // this.accountRepository.deleteAll();
    // this.accountRoleRepository.deleteAll();
    // this.accountStatusRepository.deleteAll();




    // ! Account
    // Role
    AccountRoleEntity admin = createRole("ADMIN");
    AccountRoleEntity kitchen = createRole("KITCHEN");
    AccountRoleEntity customer = createRole("USER");

    // Account Status
    AccountStatusEntity active = createAccountStatus("ACTIVE");
    createAccountStatus("SUSPENDED");
    createAccountStatus("DEACTIVATED");

    // Demo Account
    createAccount("90000001", "Password123!", customer, active);
    createAccount("90000002", "Password123!", kitchen, active);
    AccountEntity adminAcc =
        createAccount("90000003", "Password123!", admin, active);

    // ! Item
    // Item Category
    ItemCategoryEntity main = createItemCategory("MAIN_COURSE");
    ItemCategoryEntity drink = createItemCategory("DRINK");
    createItemCategory("SIDE_DISH");

    // Demo items
    ItemEntity dish1 = createItem("雞腿飯", 48.0, main, adminAcc, "");
    ItemEntity dish2 = createItem("番茄義大利麵", 52.0, main, adminAcc, "");
    ItemEntity drink1 = createItem("凍檸茶", 3.0, drink, adminAcc, "COLD");
    ItemEntity drink2 = createItem("熱咖啡", 0.0, drink, adminAcc, "HOT");

    // ! Menu
    // Menu Status
    MenuStatusEntity available = createMenuStatus("AVAILABLE");
    createMenuStatus("HIDDEN");
    createMenuStatus("DRAFT");
    createMenuStatus("SOLD_OUT");

    // menuDayRepository
    for (DayOfWeek day : DayOfWeek.values()) {
      createMenuDay(day.name());
    }

    // Demo Menu
    MenuDayEntity today = this.menuDayRepository
        .findByDay(LocalDate.now().getDayOfWeek().name()).orElseThrow();
    LocalTime startTime = LocalTime.of(20, 00);
    LocalDateTime startDate = LocalDate.now().minusDays(1).atTime(startTime);

    LocalTime endTime = LocalTime.of(23, 59);
    LocalDateTime endDate = LocalDate.now().atTime(endTime);

    MenuEntity menu = createMenu(today + "'s Menu (demo)", startDate, endDate,
        today, available, adminAcc);

    // Demo Menu Item
    for (ItemEntity item : List.of(dish1, dish2, drink1, drink2)) {
      MenuItemEntity menuItem = MenuItemEntity.builder() //
          .quantity(99) //
          .menuEntity(menu) //
          .itemEntity(item) //
          .build();

      this.menuItemRepository.save(menuItem);
    }

    // ! Order
    // orderStatusRepository
    createOrderStatus("UNPAID");
    createOrderStatus("PENDING");
    createOrderStatus("PREPARING");
    createOrderStatus("READY");
    createOrderStatus("CANCEL");
    createOrderStatus("REFUNDED");

    // orderPaymentMethodRepository
    createPaymentMethod("WALLET");
    createPaymentMethod("OCTOPUS");
    createPaymentMethod("CREDIT_CARD");
    createPaymentMethod("FPS");
    createPaymentMethod("ALIPAY_HK");
    createPaymentMethod("WECHAT_PAY");
    createPaymentMethod("PAYME");

    // orderPaymentStatusRepository
    createPaymentStatus("UNPAID");
    createPaymentStatus("PAID");
    createPaymentStatus("REFUNDED");
    createPaymentStatus("FAILED");

    // orderPickupTypeRepository
    createPickupType("SCHEDULED");
    createPickupType("DINE_IN");
    createPickupType("TAKEAWAY");

    // walletTransactionTypeRepository
    createTransactionType("TOP_UP");
    createTransactionType("PAYMENT");
    createTransactionType("REFUND");
    createTransactionType("REWARD_POINTS");

    // this.accountRepository.save(null);
  }



  // ! ====

  // ! Account
  // Role
  private AccountRoleEntity createRole(String role) {
    AccountRoleEntity accountRoleEntity = AccountRoleEntity.builder() //
        .role(role) //
        .build();
    return this.accountRoleRepository.save(accountRoleEntity);
  }

  // Account Status
  private AccountStatusEntity createAccountStatus(String status) {
    AccountStatusEntity accountStatusEntity = AccountStatusEntity.builder() //
        .status(status) //
        .build();
    return this.accountStatusRepository.save(accountStatusEntity);
  }

  // Demo Accounts
  private AccountEntity createAccount(String phone, String rawPassword,
      AccountRoleEntity role, AccountStatusEntity status) {
    AccountEntity accountEntity = AccountEntity.builder() //
        .phone(phone) //
        .password(passwordEncoder.encode(rawPassword)) //
        .accountRoleEntity(role) //
        .accountStatusEntity(status).build();
    return this.accountRepository.save(accountEntity);
  }



  // ! item
  // category
  private ItemCategoryEntity createItemCategory(String category) {
    ItemCategoryEntity itemCategoryEntity = ItemCategoryEntity.builder() //
        .category(category) //
        .build();
    return this.itemCategoryRepository.save(itemCategoryEntity);
  }

  // Demo item
  private ItemEntity createItem(String name, Double price,
      ItemCategoryEntity category, AccountEntity account, String temp) {
    ItemEntity itemEntity = ItemEntity.builder() //
        .name(name) //
        .description("demo") //
        .price(price) //
        .temperature(temp) //
        .itemCategoryEntity(category) //
        .accountEntity(account) //
        .build();
    return this.itemRepository.save(itemEntity);
  }

  // ! Menu
  // Status
  private MenuStatusEntity createMenuStatus(String status) {
    MenuStatusEntity menuStatusEntity = MenuStatusEntity.builder() //
        .status(status) //
        .build(); //
    return this.menuStatusRepository.save(menuStatusEntity);
  }

  // Day
  private MenuDayEntity createMenuDay(String day) {
    MenuDayEntity menuDayEntity = MenuDayEntity.builder() //
        .day(day) //
        .build(); //
    return this.menuDayRepository.save(menuDayEntity);
  }

  // DemoMenu
  private MenuEntity createMenu(String name, LocalDateTime start,
      LocalDateTime end, MenuDayEntity today, MenuStatusEntity status,
      AccountEntity account) {
    MenuEntity menuEntity = MenuEntity.builder() //
        .name(LocalDate.now().getDayOfWeek().name() + " " + "menu") //
        .startTime(start) //
        .endTime(end) //
        .menuDayEntity(today) //
        .menuStatusEntity(status) //
        .accountEntity(account) //
        .build();

    return this.menuRepository.save(menuEntity);
  }

  // ! Order
  // orderStatusRepository
  private OrderStatusEntity createOrderStatus(String status) {
    OrderStatusEntity orderStatusEntity = OrderStatusEntity.builder() //
        .status(status) //
        .build();
    return orderStatusRepository.save(orderStatusEntity);
  }

  // orderPaymentMethodRepository
  private OrderPaymentMethodEntity createPaymentMethod(String paymentType) {
    OrderPaymentMethodEntity orderPaymentMethodEntity =
        OrderPaymentMethodEntity.builder() //
            .paymentType(paymentType).build();
    return this.orderPaymentMethodRepository.save(orderPaymentMethodEntity);
  }

  // orderPaymentStatusRepository
  private OrderPaymentStatusEntity createPaymentStatus(String status) {
    OrderPaymentStatusEntity orderPaymentStatusEntity =
        OrderPaymentStatusEntity.builder() //
            .status(status) //
            .build();
    return this.orderPaymentStatusRepository.save(orderPaymentStatusEntity);
  }

  // orderPickupTypeRepository
  private OrderPickupTypeEntity createPickupType(String type) {
    OrderPickupTypeEntity orderPickupTypeEntity =
        OrderPickupTypeEntity.builder() //
            .type(type) //
            .build();
    return this.orderPickupTypeRepository.save(orderPickupTypeEntity);
  }

  // ! Wallet
  // walletTransactionTypeRepository
  private WalletTransactionTypeEntity createTransactionType(String type) {
    WalletTransactionTypeEntity walletTransactionTypeEntity =
        WalletTransactionTypeEntity.builder() //
            .type(type) //
            .build();
    return this.walletTransactionTypeRepository
        .save(walletTransactionTypeEntity);
  }
}
