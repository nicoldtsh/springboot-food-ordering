const SIGN_IN_PAGE = "./signin.html";
const balanceEl = document.getElementById("balance");
const amountEl = document.getElementById("topup-amount");
const topupBtn = document.getElementById("topup-btn");
const msgEl = document.getElementById("msg");

function showError(message) {
  msgEl.textContent = message;
  msgEl.hidden = !message;
}

function refreshButton() {
  topupBtn.disabled = !(Number(amountEl.value) > 0);
}

async function startWalletPage() {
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
  const sessionId = new URLSearchParams(window.location.search).get("session_id");
  try {
    const wallet = sessionId ? await verifyStripeTopUp(sessionId) : await getWallet();
    balanceEl.textContent = Number(wallet.balance);
  } catch (error) {
    showError(error.message);
  }
}

topupBtn.addEventListener("click", function () {
  const amount = Number(amountEl.value);
  if (!amount) {
    return;
  }
  topupBtn.disabled = true;
  createStripeTopUp(amount).then(function (session) {
    window.location.href = session.url;
  }).catch(function (error) {
    showError(error.message);
    refreshButton();
  });
});
amountEl.addEventListener("input", refreshButton);
document.getElementById("amount-chips").addEventListener("click", function (event) {
  const chip = event.target.closest(".item");
  if (!chip) {
    return;
  }
  amountEl.value = chip.dataset.amount;
  document.querySelectorAll("#amount-chips .item").forEach(function (item) {
    item.classList.toggle("selected", item === chip);
  });
  refreshButton();
});
startWalletPage();
