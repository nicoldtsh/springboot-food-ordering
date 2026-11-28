const SIGN_IN_PAGE = "./signin.html";
const EMPTY_TEXT = "尚無訂單";
const CURRENCY_PREFIX = "$";
const PAYMENT_UNPAID = "UNPAID";

const metaEl = document.getElementById("meta");
const listEl = document.getElementById("list");
const msgEl = document.getElementById("msg");

function redirectToSignIn() {
  window.location.href = SIGN_IN_PAGE;
}

function showError(text) {
  msgEl.textContent = text;
}

function showEmpty() {
  metaEl.textContent = EMPTY_TEXT;
  listEl.innerHTML = "";
}

function createOrderCard(order) {
  const div = document.createElement("div");
  div.className = "item";
  const meal = [order.dishName, order.drinkName].filter(Boolean).join(" + ");
  div.innerHTML =
    "<h3>" + order.orderNumber + " · " + CURRENCY_PREFIX + order.total + "</h3>" +
    "<p>" + meal + "</p>" +
    "<p>訂單 " + order.status + " · 付款 " + order.paymentStatus + "</p>";
    addPayButtonIfNeeded(div, order)
  return div;

  
}

function renderOrders(orders) {
  if (!orders || orders.length === 0) {
    showEmpty();
    return;
  }
  metaEl.textContent = "共 " + orders.length + " 筆";
  listEl.innerHTML = "";
  orders.forEach((order) => {
    listEl.appendChild(createOrderCard(order));
  });
}

async function startHistoryPage() {
  try {
    await me();
  } catch (e) {
    redirectToSignIn();
    return;
  }
  try {
    const orders = await listMyOrders();
    renderOrders(orders);
  } catch (e) {
    showError(e.message);
  }
}




function addPayButtonIfNeeded(div, order) {
  if (order.paymentStatus !== UNPAID) {
    return;
  }
  const button = document.createElement("button");
  button.type = "button";
  button.textContent = "錢包付款";
  button.addEventListener("click", () => {
    onPayClicked(order.orderId);
  });
  div.appendChild(button);
}

async function onPayClicked(orderId) {
  showError("");
  try {
    await payOrderByWallet(orderId);
    const orders = await listMyOrders();
    renderOrders(orders);
  } catch (e) {
    showError(e.message);
  }
}
startHistoryPage();