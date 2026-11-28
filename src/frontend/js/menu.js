const SIGN_IN_PAGE = "./signin.html";
const DRINK_PAGE = "./drink.html";
const SELECTED_DISH_KEY = "selectedDishMenuItemId";
const SHOW_CART_BAR_KEY = "showCartBar";
const STATUS_ACTIVE = "點餐開放中";
const STATUS_INACTIVE = "點餐未開放";
const LAST_ORDER_PREFIX = "最後下單時間 ";
const MISSING_END_TIME = "未設定";

const statusLabel = document.getElementById("status-label");
const lastOrderEl = document.getElementById("last-order");
const accountPanel = document.getElementById("account-panel");
const dishesEl = document.getElementById("dishes");
const cartBar = document.getElementById("cart-bar");

function redirectToSignIn() {
  window.location.href = SIGN_IN_PAGE;
}

function formatPrice(price) {
  const amount = Number(price);
  if (Number.isInteger(amount)) {
    return "$" + amount;
  }
  return "$" + amount.toFixed(2);
}

function formatLastOrderTime(endTime) {
  if (!endTime) {
    return MISSING_END_TIME;
  }
  if (Array.isArray(endTime)) {
    const hour = String(endTime[3] || 0).padStart(2, "0");
    const minute = String(endTime[4] || 0).padStart(2, "0");
    return hour + ":" + minute;
  }
  const date = new Date(endTime);
  if (Number.isNaN(date.getTime())) {
    return MISSING_END_TIME;
  }
  return date.toLocaleTimeString("zh-HK", {
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
  });
}

function statusText(menu) {
  return menu.orderable ? STATUS_ACTIVE : STATUS_INACTIVE;
}

function createDishCard(item, orderable) {
  const button = document.createElement("button");
  button.type = "button";
  button.className = "row dish";
  button.disabled = !orderable;
  button.innerHTML =
    '<div class="content column">' +
      '<p class="name"></p>' +
      '<p class="price"></p>' +
    "</div>";
  button.querySelector(".name").textContent = item.name;
  button.querySelector(".price").textContent = formatPrice(item.price);
  if (item.imageUrl) {
    const image = document.createElement("img");
    image.src = imageSrc(item.imageUrl);
    image.alt = item.name;
    button.appendChild(image);
  }
  button.addEventListener("click", function () {
    sessionStorage.setItem(SELECTED_DISH_KEY, String(item.menuItemId));
    window.location.href = DRINK_PAGE + "?menuItemId=" + item.menuItemId;
  });
  return button;
}

function renderDishes(menu) {
  dishesEl.innerHTML = "";
  (menu.dishes || []).forEach(function (item) {
    dishesEl.appendChild(createDishCard(item, menu.orderable));
  });
}

const ACTIVE_STATUSES = ["PENDING", "PREPARING", "READY"];
const READY_TEXT = "可取餐";
const WAIT_TEXT = "準備中";
const activeOrderEl = document.getElementById("active-order");
const orderDivider = document.getElementById("order-divider");
const activeNo = document.getElementById("active-no");
const activeStatus = document.getElementById("active-status");
const orderDetail = document.getElementById("order-detail");

function pickupCode(value) {
  const parts = String(value || "").split("-");
  return "#" + (parts[parts.length - 1] || "0000");
}

function renderActiveOrder(orders) {
  const current = (orders || []).find(function (order) {
    return ACTIVE_STATUSES.indexOf(order.status) !== -1;
  });
  activeOrderEl.hidden = !current;
  orderDivider.hidden = !current;
  if (!current) {
    return;
  }
  const href = "./transaction.html";
  orderDetail.href = href;
  activeNo.textContent = pickupCode(current.orderNumber);
  const ready = current.status === "READY";
  activeStatus.textContent = ready ? READY_TEXT : WAIT_TEXT;
  activeStatus.classList.toggle("is-ready", ready);
}

function renderMenu(menu) {
  statusLabel.textContent = statusText(menu) + "・" + LAST_ORDER_PREFIX;
  lastOrderEl.textContent = formatLastOrderTime(menu.endTime);
  renderDishes(menu);
}

function showCartBar() {
  cartBar.hidden = false;
  document.body.classList.add("has-cart-bar");
}

function hideCartBar() {
  cartBar.hidden = true;
  document.body.classList.remove("has-cart-bar");
  sessionStorage.removeItem(SHOW_CART_BAR_KEY);
}

function cartHasItems(cart) {
  return Boolean(cart && !cart.empty && cart.sets && cart.sets.length > 0);
}

async function refreshCartBar() {
  try {
    const cart = await getCart();
    if (cartHasItems(cart)) {
      showCartBar();
      return;
    }
  } catch (error) {
    hideCartBar();
    return;
  }
  hideCartBar();
}

async function startMenuPage() {
  try {
    await me();
  } catch (error) {
    redirectToSignIn();
    return;
  }
  try {
    const data = await todayMenu();
    renderMenu(data);
    renderActiveOrder(await listMyOrders());
    await refreshCartBar();
  } catch (error) {
    statusLabel.textContent = error.message;
  }
}

startMenuPage();

document.getElementById("menu-toggle").addEventListener("click", function () {
  accountPanel.hidden = !accountPanel.hidden;
});
document.addEventListener("click", function (event) {
  if (!event.target.closest(".account-menu")) {
    accountPanel.hidden = true;
  }
});
document.getElementById("logout-btn").addEventListener("click", function () {
  logout().finally(function () {
    window.location.href = SIGN_IN_PAGE;
  });
});
