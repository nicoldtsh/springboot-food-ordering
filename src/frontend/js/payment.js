const SIGN_IN_PAGE = "./signin.html";
const CHECKOUT_PAGE = "./checkout.html";
const ORDER_KEY = "lastOrderSummary";

const subtotalEl = document.getElementById("subtotal");
const totalEl = document.getElementById("total");
const balanceEl = document.getElementById("balance");
const shortBalanceEl = document.getElementById("short-balance");
const walletCard = document.getElementById("wallet-card");
const topupBox = document.getElementById("topup-box");
const topupAmount = document.getElementById("topup-amount");
const topupBtn = document.getElementById("topup-btn");
const payBtn = document.getElementById("pay-btn");
const msgEl = document.getElementById("msg");

let order = null;
let wallet = null;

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

function hasEnoughBalance() {
  return Number(wallet.balance) >= Number(order.total);
}

function refreshTopUpButton() {
  topupBtn.disabled = !(Number(topupAmount.value) > 0);
}

function render() {
  subtotalEl.textContent = formatPrice(order.total);
  totalEl.textContent = formatPrice(order.total);
  balanceEl.textContent = formatPrice(wallet.balance);
  shortBalanceEl.textContent = formatPrice(wallet.balance);
  const enough = hasEnoughBalance();
  walletCard.hidden = !enough;
  topupBox.hidden = enough;
  payBtn.hidden = !enough;
  topupBtn.hidden = enough;
  refreshTopUpButton();
}

async function payAndGoToCheckout() {
  await payOrderByWallet(order.orderId);
  window.location.href = CHECKOUT_PAGE + "?orderNumber=" + encodeURIComponent(order.orderNumber);
}

async function onTopUpClicked() {
  showError("");
  const amount = Number(topupAmount.value);
  if (!amount || amount <= 0) {
    showError("請輸入想增值的金額。");
    return;
  }
  topupBtn.disabled = true;
  try {
    const session = await createStripeTopUp(amount);
    window.location.href = session.url;
  } catch (error) {
    showError(error.message || "建立 Stripe 付款失敗。");
    refreshTopUpButton();
  }
}

async function startPaymentPage() {
  try {
    await me();
  } catch (error) {
    redirectToSignIn();
    return;
  }
  const raw = sessionStorage.getItem(ORDER_KEY);
  if (!raw) {
    showError("找不到訂單，請由購物車重新落單。");
    return;
  }
  order = JSON.parse(raw);
  const sessionId = new URLSearchParams(window.location.search).get("session_id");
  try {
    wallet = sessionId ? await verifyStripeTopUp(sessionId) : await getWallet();
    render();
  } catch (error) {
    showError(error.message);
  }
}

payBtn.addEventListener("click", function () {
  payAndGoToCheckout().catch(function (error) {
    showError(error.message);
  });
});
topupBtn.addEventListener("click", function () {
  onTopUpClicked();
});
topupAmount.addEventListener("input", refreshTopUpButton);
document.getElementById("amount-chips").addEventListener("click", function (event) {
  const chip = event.target.closest(".item");
  if (!chip) {
    return;
  }
  topupAmount.value = chip.dataset.amount;
  document.querySelectorAll("#amount-chips .item").forEach(function (item) {
    item.classList.toggle("selected", item === chip);
  });
  refreshTopUpButton();
});
startPaymentPage();
