const SIGN_IN_PAGE = "./signin.html";
const HOME_PAGE = "./menu.html";
const ROLE_ADMIN = "ADMIN";
const ROLE_USER = "USER";
const ROLE_KITCHEN = "KITCHEN";
const STATUS_ACTIVE = "ACTIVE";
const STATUS_DISABLED = "SUSPENDED";
const ROLE_LABEL = { USER: "用戶", KITCHEN: "廚房", ADMIN: "管理員" };
const ROLES = [ROLE_USER, ROLE_KITCHEN, ROLE_ADMIN];

const metaEl = document.getElementById("meta");
const listEl = document.getElementById("list");
const msgEl = document.getElementById("msg");
let editingId = null;
let currentAccounts = [];
let meAccount = null;

function showError(text) {
  msgEl.textContent = text || "";
  msgEl.hidden = !text;
}

function createAccountCard(account, index) {
  const card = document.createElement("article");
  card.className = "account-card";
  const editing = editingId === account.id;
  const active = account.status === STATUS_ACTIVE;
  const head = document.createElement("div");
  head.className = "account-head";
  const title = document.createElement("p");
  title.textContent = "#" + (index + 1) + " · " + account.phone;
  const badge = document.createElement("span");
  badge.className = "kitchen-badge " + (active ? "preparing" : "pending");
  badge.textContent = active ? "啟用中" : "已停用";
  head.append(title, badge);
  const roleRow = document.createElement("div");
  roleRow.className = "account-role";
  roleRow.innerHTML = "<span>帳號身分</span><span></span>";
  roleRow.querySelector("span:last-child").textContent =
    ROLE_LABEL[account.role] || account.role;
  card.append(head, roleRow);
  let selectedRole = account.role;
  if (editing) {
    const chips = document.createElement("div");
    chips.className = "chip";
    ROLES.forEach(function (role) {
      const chip = document.createElement("button");
      chip.type = "button";
      chip.className = "item" + (role === selectedRole ? " selected" : "");
      chip.textContent = ROLE_LABEL[role];
      chip.addEventListener("click", function () {
        if (meAccount && Number(account.id) === Number(meAccount.id)) {
          showError("不能修改自己的角色");
          return;
        }
        if (isLastActiveAdmin(account) && role !== ROLE_ADMIN) {
          showError("不能移除最後一位管理員");
          return;
        }
        selectedRole = role;
        chips.querySelectorAll(".item").forEach(function (item) {
          item.classList.toggle("selected", item === chip);
        });
      });
      chips.appendChild(chip);
    });
    card.appendChild(chips);
  }
  const actions = document.createElement("div");
  actions.className = "account-actions";
  const statusBtn = document.createElement("button");
  statusBtn.type = "button";
  statusBtn.className = "text-action";
  statusBtn.textContent = active ? "停用" : "啟用";
  const isSelf = meAccount && Number(account.id) === Number(meAccount.id);
  if (isSelf) {
    statusBtn.disabled = true;
    statusBtn.textContent = "不可更改";
  }
  statusBtn.addEventListener("click", function () {
    if (isSelf) {
      showError("不能修改自己的狀態");
      return;
    }
    onStatusClicked(
      account.id,
      active ? STATUS_DISABLED : STATUS_ACTIVE,
      active ? "Disabled by admin" : "Enabled by admin",
    );
  });
  const editBtn = document.createElement("button");
  editBtn.type = "button";
  editBtn.className = "bottom-btn outline";
  editBtn.textContent = editing ? "更新" : "編輯";
  if (isSelf) {
    editBtn.disabled = true;
    editBtn.textContent = "不可更改角色";
  }
  editBtn.addEventListener("click", function () {
    if (isSelf) {
      showError("不能修改自己的角色");
      return;
    }
    if (!editing) {
      editingId = account.id;
      renderAccounts(currentAccounts);
      return;
    }
    onRoleClicked(account.id, selectedRole);
  });
  actions.append(statusBtn, editBtn);
  card.appendChild(actions);
  return card;
}

function renderAccounts(accounts) {
  currentAccounts = accounts;
  listEl.innerHTML = "";
  metaEl.textContent = "共 " + accounts.length + " 個帳號";
  accounts.forEach(function (account, index) {
    listEl.appendChild(createAccountCard(account, index));
  });
}

async function reloadAccounts() {
  renderAccounts(await listAdminAccounts());
}

function isLastActiveAdmin(account) {
  if (
    !account ||
    account.role !== ROLE_ADMIN ||
    account.status !== STATUS_ACTIVE
  ) {
    return false;
  }
  return (
    currentAccounts.filter(function (item) {
      return item.role === ROLE_ADMIN && item.status === STATUS_ACTIVE;
    }).length <= 1
  );
}

async function onRoleClicked(accountId, role) {
  showError("");
  const target = currentAccounts.find(function (item) {
    return item.id === accountId;
  });
  if (meAccount && Number(accountId) === Number(meAccount.id)) {
    showError("不能修改自己的角色");
    renderAccounts(currentAccounts);
    return;
  }
  if (isLastActiveAdmin(target) && role !== ROLE_ADMIN) {
    showError("不能移除最後一位管理員");
    renderAccounts(currentAccounts);
    return;
  }
  try {
    await updateAccountRole(accountId, role);
    editingId = null;
    await reloadAccounts();
  } catch (error) {
    showError(error.message);
    renderAccounts(currentAccounts);
  }
}

async function onStatusClicked(accountId, status, reason) {
  showError("");
  if (meAccount && Number(accountId) === Number(meAccount.id)) {
    showError("不能修改自己的狀態");
    renderAccounts(currentAccounts);
    return;
  }
  try {
    await updateAccountStatus(accountId, status, reason);
    await reloadAccounts();
  } catch (error) {
    showError(error.message);
    renderAccounts(currentAccounts);
  }
}

async function startAdminAccountsPage() {
  try {
    meAccount = await me();
  } catch (error) {
    window.location.href = SIGN_IN_PAGE;
    return;
  }
  if (meAccount.role !== ROLE_ADMIN) {
    window.location.href = HOME_PAGE;
    return;
  }
  const panel = document.getElementById("account-panel");
  document
    .getElementById("menu-toggle")
    .addEventListener("click", function (event) {
      event.stopPropagation();
      panel.hidden = false;
      panel.classList.toggle("is-open");
    });
  document.getElementById("logout-btn").addEventListener("click", function () {
    logout().finally(function () {
      window.location.href = SIGN_IN_PAGE;
    });
  });
  try {
    await reloadAccounts();
  } catch (error) {
    showError(error.message);
  }
}

startAdminAccountsPage();
