const API_BASE = "http://localhost:8080";

function imageSrc(url) {
  if (!url) {
    return "";
  }
  if (url.startsWith("http://") || url.startsWith("https://")) {
    return url;
  }
  return API_BASE + url;
}

async function api(path, options = {}) {
  const response = await fetch(API_BASE + path, {
    credentials: "include",
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    },
    ...options,
  });

  let data = null;
  const text = await response.text();
  if (text) {
    data = JSON.parse(text);
  }

  if (!response.ok) {
    const message = (data && data.error) || "Request failed";
    throw new Error(message);
  }
  return data;
}

function register(phone, password) {
  return api("/api/auth/register", {
    method: "POST",
    body: JSON.stringify({ phone, password }),
  });
}

function login(phone, password) {
  return api("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({ phone, password }),
  });
}

function logout() {
  return api("/api/auth/logout", { method: "POST" });
}

function me() {
  return api("/api/auth/me");
}

function todayMenu() {
  return api("/api/menus/today");
}

function saveCart(payload) {
  return api("/api/cart", {
    method: "PUT",
    body: JSON.stringify(payload),
  });
}

function getCart() {
  return api("/api/cart");
}

function clearCart() {
  return api("/api/cart", { method: "DELETE" });
}

function duplicateCartSet(setId) {
  return api("/api/cart/sets/" + setId + "/duplicate", { method: "POST" });
}

function deleteCartSet(setId) {
  return api("/api/cart/sets/" + setId, { method: "DELETE" });
}

function updateCartDrink(setId, drinkMenuItemId) {
  return api("/api/cart/sets/" + setId + "/drink", {
    method: "PUT",
    body: JSON.stringify({ drinkMenuItemId }),
  });
}

function checkoutOrder(pickupType) {
  return api("/api/orders/checkout", {
    method: "POST",
    body: JSON.stringify({ pickupType }),
  });
}

function listMyOrders() {
  return api("/api/orders");
}

function listKitchenOrders() {
  return api("/api/kitchen/orders");
}

function updateKitchenStatus(orderId, status) {
  return api("/api/kitchen/orders/" + orderId + "/status", {
    method: "POST",
    body: JSON.stringify({ status: status }),
  });
}

function getWallet() {
  return api("/api/wallet");
}

function topUpWallet(amount) {
  return api("/api/wallet/top-up", {
    method: "POST",
    body: JSON.stringify({ amount: amount }),
  });
}

function payOrderByWallet(orderId) {
  return api("/api/wallet/pay/" + orderId, { method: "POST" });
}

function createStripeTopUp(amount) {
  return api("/api/wallet/stripe/session", {
    method: "POST",
    body: JSON.stringify({ amount }),
  });
}

function verifyStripeTopUp(sessionId) {
  return api("/api/wallet/stripe/verify", {
    method: "POST",
    body: JSON.stringify({ sessionId }),
  });
}

function listAdminAccounts() {
  return api("/api/admin/accounts");
}

function updateAccountRole(accountId, role) {
  return api("/api/admin/accounts/" + accountId + "/role", {
    method: "POST",
    body: JSON.stringify({ role: role }),
  });
}

function updateAccountStatus(accountId, status, reason) {
  return api("/api/admin/accounts/" + accountId + "/status", {
    method: "POST",
    body: JSON.stringify({ status: status, reason: reason }),
  });
}

function listAdminItems() {
  return api("/api/admin/items");
}

function createAdminItem(payload) {
  return api("/api/admin/items", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

function listAdminMenus() {
  return api("/api/admin/menus");
}

function createAdminMenu(payload) {
  return api("/api/admin/menus", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

function updateAdminMenuTime(menuId, startTime, endTime) {
  return api("/api/admin/menus/" + menuId + "/time", {
    method: "POST",
    body: JSON.stringify({ startTime: startTime, endTime: endTime }),
  });
}

function updateAdminMenuStatus(menuId, status) {
  return api("/api/admin/menus/" + menuId + "/status", {
    method: "POST",
    body: JSON.stringify({ status: status }),
  });
}
function uploadItemImage(file) {
  const body = new FormData();
  body.append("file", file, "item.jpg");
  return fetch(API_BASE + "/api/admin/items/image", {
    method: "POST",
    credentials: "include",
    body: body,
  }).then(function (response) {
    return response.json().then(function (data) {
      if (!response.ok) {
        throw new Error(data.error || "圖片上傳失敗");
      }
      return data;
    });
  });
}

function getMyOrder(orderNumber) {
  return api("/api/orders/" + encodeURIComponent(orderNumber));
}

function updateAdminMenuItems(menuId, itemIds, quantity) {
  return api("/api/admin/menus/" + menuId + "/items", {
    method: "POST",
    body: JSON.stringify({ itemIds: itemIds, quantity: quantity }),
  });
}
