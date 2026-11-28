const SIGN_IN_PAGE = "./signin.html";
const DRINK_PAGE = "./drink.html";
const EMPTY_HINT = "購物車是空的";

const setsEl = document.getElementById("sets");
const emptyEl = document.getElementById("cart-empty");
const msgEl = document.getElementById("msg");
const pickupBar = document.getElementById("pickup-bar");
const totalEl = document.getElementById("cart-total");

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

function showError(message) {
  msgEl.textContent = message;
  msgEl.hidden = !message;
}

function setsOf(cart) {
  if (cart && cart.sets && cart.sets.length) {
    return cart.sets;
  }
  return [];
}

function setTotal(set) {
  return Number(set.dishPrice) + Number(set.drinkPrice);
}

function iconButton(label, href) {
  const button = document.createElement(href ? "a" : "button");
  button.className = "set-icon";
  button.setAttribute("aria-label", label);
  if (href) {
    button.href = href;
  } else {
    button.type = "button";
  }
  return button;
}

function createSetCard(set) {
  const card = document.createElement("article");
  card.className = "cart-set";
  if (set.dishImageUrl) {
    const image = document.createElement("img");
    image.className = "set-image";
    image.src = imageSrc(set.dishImageUrl);
    image.alt = set.dishName;
    card.appendChild(image);
  }
  const info = document.createElement("div");
  info.className = "set-info";
  const line = document.createElement("div");
  line.className = "set-line";
  const names = document.createElement("p");
  names.className = "set-names";
  const dishName = document.createElement("span");
  dishName.textContent = set.dishName;
  const dishPrice = document.createElement("span");
  dishPrice.textContent = formatPrice(set.dishPrice);
  names.append(dishName, dishPrice);
  const total = document.createElement("p");
  total.className = "set-sum";
  total.textContent = formatPrice(setTotal(set));
  line.append(names, total);
  const drink = document.createElement("p");
  drink.className = "set-drink";
  const drinkName = document.createElement("span");
  drinkName.textContent = set.drinkName;
  const drinkPrice = document.createElement("span");
  drinkPrice.textContent = "+" + formatPrice(set.drinkPrice);
  drink.append(drinkName, drinkPrice);
  info.append(line, drink);
  const divider = document.createElement("hr");
  const actions = document.createElement("div");
  actions.className = "set-actions";
  const copyBtn = document.createElement("button");
  copyBtn.type = "button";
  copyBtn.className = "copy-btn";
  copyBtn.textContent = "複製";
  copyBtn.addEventListener("click", function () {
    duplicateCartSet(set.setId).then(renderCart).catch(function (error) {
      showError(error.message);
    });
  });
  const edit = iconButton("修改飲品", DRINK_PAGE + "?menuItemId=" + set.dishMenuItemId + "&setId=" + encodeURIComponent(set.setId));
  edit.innerHTML = '<svg class="icon-20"><use href="./icons.svg#icon-edit-sm"></use></svg>';
  const remove = iconButton("刪除這一套");
  remove.innerHTML = '<svg class="icon-20"><use href="./icons.svg#icon-trash-sm"></use></svg>';
  remove.addEventListener("click", function () {
    deleteCartSet(set.setId).then(renderCart).catch(function (error) {
      showError(error.message);
    });
  });
  actions.append(copyBtn, edit, remove);
  card.append(info, divider, actions);
  return card;
}

function renderCart(cart) {
  const sets = setsOf(cart);
  setsEl.innerHTML = "";
  showError("");
  if (!sets.length) {
    emptyEl.hidden = false;
    pickupBar.hidden = true;
    document.body.classList.remove("has-cart-bar");
    return;
  }
  emptyEl.hidden = true;
  let total = 0;
  sets.forEach(function (set) {
    total += setTotal(set);
    setsEl.appendChild(createSetCard(set));
  });
  totalEl.textContent = formatPrice(total);
  pickupBar.hidden = false;
  document.body.classList.add("has-cart-bar");
}

async function startCartPage() {
  try {
    await me();
  } catch (error) {
    redirectToSignIn();
    return;
  }
  try {
    renderCart(await getCart());
  } catch (error) {
    showError(error.message);
  }
}

startCartPage();
