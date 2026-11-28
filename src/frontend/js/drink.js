const SIGN_IN_PAGE = "./signin.html";
const MENU_PAGE = "./menu.html";
const CART_PAGE = "./cart.html";

const SELECTED_DISH_KEY = "selectedDishMenuItemId";
const SHOW_CART_BAR_KEY = "showCartBar";
const TEMP_HOT = "HOT";
const TEMP_COLD = "COLD";
const CLASS_ACTIVE = "is-active";
const CLASS_SELECTED = "is-selected";

const dishEl = document.getElementById("selected-dish");
const drinksEl = document.getElementById("drinks");
const hotBtn = document.getElementById("hot-btn");
const coldBtn = document.getElementById("cold-btn");
const addCartBtn = document.getElementById("add-cart");
const msgEl = document.getElementById("msg");

let menu = null;
let selectedDish = null;
let selectedDrinkId = null;
let temperature = TEMP_HOT;

function redirectToSignIn() {
  window.location.href = SIGN_IN_PAGE;
}

function readDishId() {
  const fromQuery = new URLSearchParams(window.location.search).get(
    "menuItemId",
  );
  return fromQuery || sessionStorage.getItem(SELECTED_DISH_KEY);
}

function readSetId() {
  return new URLSearchParams(window.location.search).get("setId");
}

function formatPrice(price) {
  const amount = Number(price);
  if (Number.isInteger(amount)) {
    return "$" + amount;
  }
  return "$" + amount.toFixed(2);
}

function showError(message) {
  msgEl.textContent = message;
  msgEl.hidden = false;
}

function clearError() {
  msgEl.textContent = "";
  msgEl.hidden = true;
}

function renderSelectedDish(dish) {
  dishEl.innerHTML =
    '<div class="content column"><p class="name"></p><p class="price"></p></div>';
  dishEl.querySelector(".name").textContent = dish.name;
  dishEl.querySelector(".price").textContent = formatPrice(dish.price);
  if (dish.imageUrl) {
    const image = document.createElement("img");
    image.src = imageSrc(dish.imageUrl);

    image.alt = dish.name;
    dishEl.appendChild(image);
  }
}

function drinksForTemperature() {
  return (menu.drinks || []).filter(function (drink) {
    return drink.temperature === temperature;
  });
}

function createDrinkCard(drink) {
  const button = document.createElement("button");
  button.type = "button";
  button.className = "row dish drink-card";
  if (String(drink.menuItemId) === String(selectedDrinkId)) {
    button.classList.add(CLASS_SELECTED);
  }
  button.innerHTML =
    '<div class="content column"><p class="name"></p><p class="price"></p></div>';
  button.querySelector(".name").textContent = drink.name;
  button.querySelector(".price").textContent = "+" + formatPrice(drink.price);
  if (drink.imageUrl) {
    const image = document.createElement("img");
    image.src = imageSrc(drink.imageUrl);

    image.alt = drink.name;
    button.appendChild(image);
  }
  button.addEventListener("click", function () {
    selectedDrinkId = drink.menuItemId;
    renderDrinks();
    refreshAddButton();
  });
  return button;
}

function renderDrinks() {
  drinksEl.innerHTML = "";
  drinksForTemperature().forEach(function (drink) {
    drinksEl.appendChild(createDrinkCard(drink));
  });
}

function refreshAddButton() {
  addCartBtn.disabled = !selectedDrinkId || !menu.orderable;
}

function setTemperature(nextTemperature) {
  temperature = nextTemperature;
  selectedDrinkId = null;
  hotBtn.classList.toggle(CLASS_ACTIVE, temperature === TEMP_HOT);
  coldBtn.classList.toggle(CLASS_ACTIVE, temperature === TEMP_COLD);
  renderDrinks();
  refreshAddButton();
}

async function onAddCartClicked() {
  clearError();
  if (!selectedDrinkId) {
    showError("請先選擇飲品。");
    return;
  }
  addCartBtn.disabled = true;
  try {
    const setId = readSetId();
    if (setId) {
      await updateCartDrink(setId, selectedDrinkId);
    } else {
      await saveCart({
        menuId: menu.menuId,
        dishMenuItemId: selectedDish.menuItemId,
        drinkMenuItemId: selectedDrinkId,
      });
    }
    if (setId) {
      window.location.href = CART_PAGE;
      return;
    }

    sessionStorage.setItem(SHOW_CART_BAR_KEY, "1");
    window.location.href = MENU_PAGE;
  } catch (error) {
    showError(error.message || "加入購物車失敗，請重試。");
    refreshAddButton();
  }
}

async function startDrinkPage() {
  try {
    await me();
  } catch (error) {
    redirectToSignIn();
    return;
  }
  const dishId = readDishId();
  if (!dishId) {
    window.location.href = MENU_PAGE;
    return;
  }
  try {
    menu = await todayMenu();
    selectedDish = (menu.dishes || []).find(function (dish) {
      return String(dish.menuItemId) === String(dishId);
    });
    if (!selectedDish) {
      window.location.href = MENU_PAGE;
      return;
    }
    renderSelectedDish(selectedDish);
    renderDrinks();
    refreshAddButton();
  } catch (error) {
    showError(error.message);
  }
}

hotBtn.addEventListener("click", function () {
  setTemperature(TEMP_HOT);
});
coldBtn.addEventListener("click", function () {
  setTemperature(TEMP_COLD);
});
addCartBtn.addEventListener("click", function () {
  onAddCartClicked();
});

startDrinkPage();
