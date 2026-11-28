const SIGN_IN_PAGE = "./signin.html";
const HOME_PAGE = "./menu.html";
const ROLE_KITCHEN = "KITCHEN";
const ROLE_ADMIN = "ADMIN";
const POLL_INTERVAL_MS = 3000;
const STATUS_LABEL = { PENDING: "待處理", PREPARING: "準備中", READY: "可取餐" };
const PICKUP_LABEL = { TAKEAWAY: "外賣", DINE_IN: "堂食" };
const ACTION_LABEL = { PREPARING: "準備中", READY: "可取餐" };

const listEl = document.getElementById("list");
const msgEl = document.getElementById("msg");
const tabsEl = document.getElementById("kitchen-tabs");
let orders = [];
let filter = "ALL";
let pollTimerId = null;
let isLoadingBoard = false;

function canEnterKitchen(role) {
  return role === ROLE_KITCHEN || role === ROLE_ADMIN;
}

function showError(text) {
  msgEl.textContent = text || "";
  msgEl.hidden = !text;
}

function formatTime(value) {
  const date = new Date(value);
  let hour = date.getHours();
  const suffix = hour >= 12 ? "PM" : "AM";
  hour = hour % 12 || 12;
  const minute = String(date.getMinutes()).padStart(2, "0");
  return hour + ":" + minute + " " + suffix;
}

function countOf(status) {
  return orders.filter(function (order) { return order.status === status; }).length;
}

function renderTabs() {
  tabsEl.querySelector('[data-filter="ALL"]').textContent = "全部 (" + orders.length + ")";
  tabsEl.querySelector('[data-filter="PENDING"]').textContent = "待處理 (" + countOf("PENDING") + ")";
  tabsEl.querySelector('[data-filter="PREPARING"]').textContent = "準備中 (" + countOf("PREPARING") + ")";
  tabsEl.querySelectorAll("button").forEach(function (button) {
    button.classList.toggle("is-selected", button.dataset.filter === filter);
  });
}

function createCard(order) {
  const card = document.createElement("article");
  card.className = "kitchen-card";
  const number = document.createElement("p");
  number.className = "kitchen-no";
  number.textContent = order.orderNumber;
  const row = document.createElement("div");
  row.className = "kitchen-row";
  const badge = document.createElement("span");
  badge.className = "kitchen-badge " + order.status.toLowerCase();
  badge.textContent = (STATUS_LABEL[order.status] || order.status) + " · " + (PICKUP_LABEL[order.pickupType] || "外賣");
  const time = document.createElement("p");
  time.textContent = formatTime(order.createdAt);
  row.append(badge, time);
  card.append(number, row);
  (order.sets || []).forEach(function (set, index) {
    if (index > 0) {
      card.appendChild(document.createElement("hr"));
    }
    const block = document.createElement("div");
    block.className = "kitchen-set";
    const dish = document.createElement("p");
    dish.textContent = set.dishName || "";
    const drink = document.createElement("p");
    drink.textContent = set.drinkName || "";
    block.append(dish, drink);
    card.appendChild(block);
  });
  if (order.nextStatus) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "bottom-btn";
    button.textContent = ACTION_LABEL[order.nextStatus] || order.nextStatus;
    button.addEventListener("click", function () {
      onAdvanceClicked(order.orderId, order.nextStatus);
    });
    card.appendChild(button);
  }
  return card;
}

function renderBoard() {
  renderTabs();
  listEl.innerHTML = "";
  const visible = orders.filter(function (order) {
    return filter === "ALL" || order.status === filter;
  });
  visible.forEach(function (order) {
    listEl.appendChild(createCard(order));
  });
}

async function refreshBoard() {
  if (isLoadingBoard) {
    return;
  }
  isLoadingBoard = true;
  try {
    orders = await listKitchenOrders();
    renderBoard();
  } finally {
    isLoadingBoard = false;
  }
}

function startPolling() {
  stopPolling();
  pollTimerId = window.setInterval(function () {
    refreshBoard().catch(function (error) { showError(error.message); });
  }, POLL_INTERVAL_MS);
}

function stopPolling() {
  if (pollTimerId !== null) {
    window.clearInterval(pollTimerId);
    pollTimerId = null;
  }
}

async function onAdvanceClicked(orderId, nextStatus) {
  showError("");
  try {
    await updateKitchenStatus(orderId, nextStatus);
    await refreshBoard();
  } catch (error) {
    showError(error.message);
  }
}

async function startKitchenPage() {
  let account;
  try {
    account = await me();
  } catch (error) {
    window.location.href = SIGN_IN_PAGE;
    return;
  }
  if (!canEnterKitchen(account.role)) {
    window.location.href = HOME_PAGE;
    return;
  }
  const accountPanel = document.getElementById("account-panel");
  document.getElementById("menu-toggle").addEventListener("click", function (event) {
    event.stopPropagation();
    accountPanel.hidden = false;
    accountPanel.classList.toggle("is-open");
  });
  document.getElementById("logout-btn").addEventListener("click", function () {
    logout().finally(function () { window.location.href = SIGN_IN_PAGE; });
  });
  tabsEl.addEventListener("click", function (event) {
    const button = event.target.closest("button");
    if (!button) {
      return;
    }
    filter = button.dataset.filter;
    renderBoard();
  });
  await refreshBoard();
  startPolling();
}

startKitchenPage();
