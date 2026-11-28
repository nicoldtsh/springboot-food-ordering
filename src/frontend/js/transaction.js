const SIGN_IN_PAGE = "./signin.html";
const TOP_UP = "TOP_UP";
const listEl = document.getElementById("tx-list");
const msgEl = document.getElementById("msg");

function formatPrice(price) {
  const amount = Number(price);
  if (Number.isInteger(amount)) {
    return "$" + amount;
  }
  return "$" + amount.toFixed(2);
}

function formatDate(value) {
  const date = new Date(value);
  return date.getDate() + " - " + (date.getMonth() + 1) + " - " + date.getFullYear();
}

function showError(message) {
  msgEl.textContent = message;
  msgEl.hidden = !message;
}

function createSet(set) {
  const block = document.createElement("div");
  block.className = "tx-set";
  const dish = document.createElement("div");
  dish.className = "tx-dish";
  const names = document.createElement("p");
  names.innerHTML = "<span></span><span></span>";
  names.querySelector("span").textContent = set.dishName || "";
  names.querySelector("span:last-child").textContent = formatPrice(set.dishPrice);
  const sum = document.createElement("p");
  sum.textContent = formatPrice(Number(set.dishPrice) + Number(set.drinkPrice || 0));
  dish.append(names, sum);
  const drink = document.createElement("p");
  drink.className = "tx-drink";
  drink.innerHTML = "<span></span><span></span>";
  drink.querySelector("span").textContent = set.drinkName || "";
  drink.querySelector("span:last-child").textContent = formatPrice(set.drinkPrice);
  block.append(dish, drink);
  return block;
}

function createCard(tx) {
  const card = document.createElement("article");
  card.className = "tx-card";
  const head = document.createElement("div");
  head.className = "tx-head";
  head.innerHTML = "<p></p><p></p>";
  head.querySelector("p").textContent = formatDate(tx.createdAt);
  head.querySelector("p:last-child").textContent = formatPrice(tx.amount);
  card.appendChild(head);
  if (tx.type === TOP_UP || !tx.sets || !tx.sets.length) {
    const label = document.createElement("p");
    label.className = "tx-label";
    label.textContent = tx.type === TOP_UP ? "錢包充值" : "錢包交易";
    card.appendChild(label);
    return card;
  }
  tx.sets.forEach(function (set, index) {
    if (index > 0) {
      card.appendChild(document.createElement("hr"));
    }
    card.appendChild(createSet(set));
  });
  return card;
}

async function startTransactionPage() {
  try {
    await me();
  } catch (error) {
    window.location.href = SIGN_IN_PAGE;
    return;
  }
  document.getElementById("menu-toggle").addEventListener("click", function () {
    document.getElementById("account-panel").classList.toggle("hidden");
  });
  document.getElementById("logout-btn").addEventListener("click", function () {
    logout().finally(function () { window.location.href = SIGN_IN_PAGE; });
  });
  try {
    const wallet = await getWallet();
    listEl.innerHTML = "";
    (wallet.transactions || []).forEach(function (tx) {
      listEl.appendChild(createCard(tx));
    });
  } catch (error) {
    showError(error.message);
  }
}

startTransactionPage();
