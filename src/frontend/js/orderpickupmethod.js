const SIGN_IN_PAGE = "./signin.html";
const CART_PAGE = "./cart.html";
const PAYMENT_PAGE = "./payment.html";
const PICKUP_TAKEAWAY = "TAKEAWAY";
const PICKUP_DINE_IN = "DINE_IN";
const CLASS_SELECTED = "is-selected";

const optionsEl = document.getElementById("pickup-options");
const placeOrderBtn = document.getElementById("place-order");
const msgEl = document.getElementById("msg");

let pickupType = PICKUP_TAKEAWAY;

function redirectToSignIn() {
  window.location.href = SIGN_IN_PAGE;
}

function showError(message) {
  msgEl.textContent = message;
  msgEl.hidden = !message;
}

function selectPickup(nextType) {
  pickupType = nextType;
  optionsEl.querySelectorAll(".pickup-card").forEach(function (card) {
    card.classList.toggle(CLASS_SELECTED, card.dataset.pickup === pickupType);
  });
}

async function onPlaceOrderClicked() {
  showError("");
  placeOrderBtn.disabled = true;
  try {
    const order = await checkoutOrder(pickupType);
    sessionStorage.setItem("lastOrderSummary", JSON.stringify(order));
    window.location.href = PAYMENT_PAGE + "?orderId=" + order.orderId + "&orderNumber=" + encodeURIComponent(order.orderNumber);
  } catch (error) {
    showError(error.message || "落單失敗，請重試。");
    placeOrderBtn.disabled = false;
  }
}

async function startPickupPage() {
  try {
    await me();
  } catch (error) {
    redirectToSignIn();
    return;
  }
  try {
    const cart = await getCart();
    const hasOrder = Boolean(sessionStorage.getItem("lastOrderSummary"));
    if ((!cart || cart.empty || !cart.sets || !cart.sets.length) && !hasOrder) {
      window.location.href = CART_PAGE;
      return;
    }
  } catch (error) {
    showError(error.message);
  }
  document.body.classList.add("has-cart-bar");
}

optionsEl.addEventListener("click", function (event) {
  const card = event.target.closest(".pickup-card");
  if (!card) {
    return;
  }
  selectPickup(card.dataset.pickup);
});
placeOrderBtn.addEventListener("click", function () {
  onPlaceOrderClicked();
});

startPickupPage();
