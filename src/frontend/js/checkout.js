const SIGN_IN_PAGE = "./signin.html";
const STATUS_READY = "READY";
const READY_LABEL = "可以取餐";
const WAIT_LABEL = "準備中...";
const POLL_MS = 4000;

const pickupNo = document.getElementById("pickup-no");
const statusPill = document.getElementById("status-pill");
const msgEl = document.getElementById("msg");
let orderNumber = "";

function pickupCode(value) {
  const parts = String(value || "").split("-");
  return "#" + (parts[parts.length - 1] || "0000");
}

function showError(message) {
  msgEl.textContent = message;
  msgEl.hidden = !message;
}

function renderStatus(order) {
  pickupNo.textContent = pickupCode(order.orderNumber);
  document.getElementById("detail-btn").href = "./transaction.html";
  const ready = order.status === STATUS_READY;
  statusPill.textContent = ready ? READY_LABEL : WAIT_LABEL;
  statusPill.classList.toggle("is-ready", ready);
}

async function refreshStatus() {
  const order = await getMyOrder(orderNumber);
  renderStatus(order);
}

async function startCheckoutPage() {
  try {
    await me();
  } catch (error) {
    window.location.href = SIGN_IN_PAGE;
    return;
  }
  orderNumber = new URLSearchParams(window.location.search).get("orderNumber");
  if (!orderNumber) {
    showError("找不到訂單編號。");
    return;
  }
  try {
    await refreshStatus();
    window.setInterval(function () {
      refreshStatus().catch(function (error) { showError(error.message); });
    }, POLL_MS);
  } catch (error) {
    showError(error.message);
  }
}

startCheckoutPage();
