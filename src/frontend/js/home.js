const SIGN_IN_PAGE = "./signin.html";
const ROLE_USER = "USER";
const ROLE_KITCHEN = "KITCHEN";
const ROLE_ADMIN = "ADMIN";

const LINK_MENU = { href: "./menu.html", label: "今日菜單" };
const LINK_CART = { href: "./cart.html", label: "購物車" };
const LINK_HISTORY = { href: "./history.html", label: "訂單紀錄" };
const LINK_WALLET = { href: "./wallet.html", label: "錢包" };
const LINK_KITCHEN = { href: "./kitchen.html", label: "廚房看板" };
const LINK_ACCOUNTS = { href: "./admin-accounts.html", label: "帳號管理" };
const LINK_ADMIN_MENU = { href: "./admin-menu.html", label: "菜單管理" };

const LINKS_BY_ROLE = {
  [ROLE_USER]: [LINK_MENU, LINK_CART, LINK_HISTORY, LINK_WALLET],
  [ROLE_KITCHEN]: [LINK_KITCHEN],
  [ROLE_ADMIN]: [LINK_KITCHEN, LINK_ACCOUNTS, LINK_ADMIN_MENU],
};

const infoEl = document.getElementById("info");
const navEl = document.getElementById("nav");
const msgEl = document.getElementById("msg");
const logoutBtn = document.getElementById("logout");

function redirectToSignIn() {
  window.location.href = SIGN_IN_PAGE;
}

function showError(text) {
  msgEl.textContent = text;
}

function linksForRole(role) {
  return LINKS_BY_ROLE[role] || [];
}

function createLink(link) {
  const a = document.createElement("a");
  a.href = link.href;
  a.textContent = link.label;
  return a;
}

function renderNav(role) {
  navEl.innerHTML = "";
  const links = linksForRole(role);
  links.forEach((link, index) => {
    if (index > 0) {
      navEl.append(" · ");
    }
    navEl.appendChild(createLink(link));
  });
}

function renderAccount(account) {
  if (account.role === ROLE_USER) {
    window.location.href = LINK_MENU.href;
    return;
  }
  infoEl.textContent = account.phone + " · " + account.role + " · " + account.status;
  renderNav(account.role);
}

async function onLogoutClicked() {
  showError("");
  try {
    await logout();
    redirectToSignIn();
  } catch (e) {
    showError(e.message);
  }
}

async function startHomePage() {
  try {
    const account = await me();
    renderAccount(account);
  } catch (e) {
    redirectToSignIn();
  }
}

logoutBtn.addEventListener("click", () => {
  onLogoutClicked();
});

startHomePage();