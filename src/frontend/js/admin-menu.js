const SIGN_IN_PAGE = "./signin.html";
const HOME_PAGE = "./home.html";
const ROLE_ADMIN = "ADMIN";
const STATUS_AVAILABLE = "AVAILABLE";
const STATUS_DRAFT = "DRAFT";
const CLASS_SELECTED = "selected";

const msgEl = document.getElementById("msg");
const itemBtn = document.getElementById("item-btn");
const dishListEl = document.getElementById("dish-list");
const drinkListEl = document.getElementById("drink-list");
const menuListEl = document.getElementById("menu-list");
const itemPanel = document.getElementById("item-panel");
const menuPanel = document.getElementById("menu-panel");
const itemFooter = document.getElementById("item-footer");
const menuFooter = document.getElementById("menu-footer");

let itemCategory = "MAIN_COURSE";
let itemTemperature = "";
let sourceImage = null;
let scale = 1;
let offsetX = 0;
let offsetY = 0;
const preview = document.getElementById("image-preview");
const previewCtx = preview.getContext("2d");

function showError(text) {
  msgEl.textContent = text;
  msgEl.hidden = !text;
}

function clearMessage() {
  showError("");
}

const WEEK_DAYS = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];

function pad(value) {
  return String(value).padStart(2, "0");
}

function toWeeklyDateTime(day, offset, timeValue) {
  const index = WEEK_DAYS.indexOf(day);
  const date = new Date(2026, 0, 5 + index + Number(offset));
  return date.getFullYear() + "-" + pad(date.getMonth() + 1) + "-" + pad(date.getDate()) + "T" + timeValue + ":00";
}

function startOffset() {
  const selected = document.querySelector("#start-offset .item.selected");
  return selected ? selected.dataset.offset : "0";
}

function selectedItemIds() {
  const ids = [];
  document.querySelectorAll("#dish-list input:checked, #drink-list input:checked").forEach(function (box) {
    ids.push(Number(box.value));
  });
  return ids;
}

let latestItems = [];

function refreshItemButton() {
  const name = document.getElementById("item-name").value.trim();
  const price = Number(document.getElementById("item-price").value);
  itemBtn.disabled = !name || !price;
}

function temperatureMark(temperature) {
  const mark = document.createElement("span");
  mark.className = "temp-mark";
  const icon = document.createElementNS("http://www.w3.org/2000/svg", "svg");
  icon.setAttribute("class", "icon-sm");
  const use = document.createElementNS("http://www.w3.org/2000/svg", "use");
  const isHot = temperature === "HOT";
  use.setAttribute("href", isHot ? "./icons.svg#icon-flame" : "./icons.svg#icon-cold");
  icon.appendChild(use);
  mark.append(icon, document.createTextNode(isHot ? "熱" : "凍"));
  return mark;
}

function renderChoice(container, item) {
  const label = document.createElement("label");
  const box = document.createElement("input");
  box.type = "checkbox";
  box.value = String(item.id);
  const name = document.createElement("span");
  name.textContent = item.name;
  const price = document.createElement("span");
  price.textContent = "$" + item.price;
  label.append(box, name);
  if (item.category === "DRINK") {
    label.append(temperatureMark(item.temperature));
  }
  label.append(price);
  container.appendChild(label);
}

function renderItems(items) {
  dishListEl.innerHTML = "";
  drinkListEl.innerHTML = "";
  items.forEach(function (item) {
    if (item.category === "MAIN_COURSE") {
      renderChoice(dishListEl, item);
    }
    if (item.category === "DRINK") {
      renderChoice(drinkListEl, item);
    }
  });
}

function renderMenus(menus) {
  menuListEl.innerHTML = "";
  menus.forEach(function (menu) {
    const card = document.createElement("div");
    card.className = "menu-edit";
    const title = document.createElement("p");
    title.textContent = menu.name + " · " + menu.day + " · " + menu.status;
    const offset = document.createElement("select");
    offset.innerHTML = "<option value='0'>當日開始</option><option value='-1'>前一日開始</option>";
    const start = document.createElement("input");
    start.type = "time";
    const end = document.createElement("input");
    end.type = "time";
    if (menu.startTime && menu.endTime) {
      start.value = menu.startTime.substring(11, 16);
      end.value = menu.endTime.substring(11, 16);
      offset.value = menu.startTime.substring(0, 10) === menu.endTime.substring(0, 10) ? "0" : "-1";
    }
    const timeBtn = document.createElement("button");
    timeBtn.type = "button";
    timeBtn.textContent = "更新時段";
    timeBtn.addEventListener("click", function () {
      onTimeClicked(menu.id, toWeeklyDateTime(menu.day, offset.value, start.value), toWeeklyDateTime(menu.day, 0, end.value)).catch(function (error) {
        showError(error.message);
      });
    });
    const statusBtn = document.createElement("button");
    statusBtn.type = "button";
    const nextStatus = menu.status === STATUS_AVAILABLE ? STATUS_DRAFT : STATUS_AVAILABLE;
    statusBtn.textContent = nextStatus === STATUS_AVAILABLE ? "發佈" : "收回草稿";
    statusBtn.addEventListener("click", function () {
      onStatusClicked(menu.id, nextStatus).catch(function (error) {
        showError(error.message);
      });
    });
    const actions = document.createElement("div");
    actions.className = "menu-actions";
    timeBtn.className = "bottom-btn outline";
    statusBtn.className = "bottom-btn outline";
    actions.append(timeBtn, statusBtn);
    const itemBox = document.createElement("div");
    itemBox.className = "choice-list";
    const selected = {};
    (menu.items || []).forEach(function (item) { selected[item.id] = true; });
    latestItems.forEach(function (item) {
      const label = document.createElement("label");
      const box = document.createElement("input");
      box.type = "checkbox";
      box.value = String(item.id);
      box.checked = Boolean(selected[item.id]);
      const name = document.createElement("span");
      name.textContent = item.name;
      label.append(box, name);
      itemBox.appendChild(label);
    });
    const itemBtn = document.createElement("button");
    itemBtn.type = "button";
    itemBtn.className = "bottom-btn outline";
    itemBtn.textContent = "更新品項";
    itemBtn.addEventListener("click", function () {
      const ids = [];
      itemBox.querySelectorAll("input:checked").forEach(function (box) {
        ids.push(Number(box.value));
      });
      updateAdminMenuItems(menu.id, ids, 1).then(reloadAll).catch(function (error) {
        showError(error.message);
      });
    });
    card.append(title, offset, start, end, itemBox, actions, itemBtn);
    menuListEl.appendChild(card);
  });
}

function showPanel(panelId) {
  const showItem = panelId === "item-panel";
  itemPanel.hidden = !showItem;
  menuPanel.hidden = showItem;
  itemFooter.hidden = !showItem;
  menuFooter.hidden = showItem;
  document.querySelectorAll("#admin-tabs .item").forEach(function (tab) {
    tab.classList.toggle(CLASS_SELECTED, tab.dataset.panel === panelId);
  });
}

async function reloadAll() {
  latestItems = await listAdminItems();
  const items = latestItems;
  const menus = await listAdminMenus();
  renderItems(items);
  renderMenus(menus);
}

function drawPreview() {
  preview.hidden = !sourceImage;
  document.getElementById("upload-label").hidden = Boolean(sourceImage);
  if (!sourceImage) {
    return;
  }
  const size = preview.width;
  const base = Math.max(size / sourceImage.width, size / sourceImage.height);
  const drawW = sourceImage.width * base * scale;
  const drawH = sourceImage.height * base * scale;
  previewCtx.clearRect(0, 0, size, size);
  previewCtx.drawImage(sourceImage, (size - drawW) / 2 + offsetX, (size - drawH) / 2 + offsetY, drawW, drawH);
}

function cropBlob() {
  return new Promise(function (resolve) {
    preview.toBlob(function (blob) { resolve(blob); }, "image/jpeg", 0.9);
  });
}

async function onCreateItemClicked() {
  clearMessage();
  let imageUrl = "";
  if (sourceImage) {
    const blob = await cropBlob();
    const uploaded = await uploadItemImage(blob);
    imageUrl = uploaded.imageUrl;
  }
  await createAdminItem({
    name: document.getElementById("item-name").value.trim(),
    description: "",
    price: Number(document.getElementById("item-price").value),
    category: itemCategory,
    temperature: itemTemperature,
    imageUrl: imageUrl,
  });
  await reloadAll();
}

async function onCreateMenuClicked(publish) {
  clearMessage();
  const created = await createAdminMenu({
    name: document.getElementById("menu-name").value.trim(),
    description: "",
    day: document.getElementById("menu-day").value,
    startTime: toWeeklyDateTime(document.getElementById("menu-day").value, startOffset(), document.getElementById("menu-start").value),
    endTime: toWeeklyDateTime(document.getElementById("menu-day").value, 0, document.getElementById("menu-end").value),
    itemIds: selectedItemIds(),
    quantity: Number(document.getElementById("menu-qty").value),
  });
  if (publish) {
    await updateAdminMenuStatus(created.id, STATUS_AVAILABLE);
  }
  await reloadAll();
}

async function onStatusClicked(menuId, status) {
  clearMessage();
  await updateAdminMenuStatus(menuId, status);
  await reloadAll();
}

async function onTimeClicked(menuId, startValue, endValue) {
  clearMessage();
  await updateAdminMenuTime(menuId, toApiDateTime(startValue), toApiDateTime(endValue));
  await reloadAll();
}

async function startAdminMenuPage() {
  try {
    const account = await me();
    if (account.role !== ROLE_ADMIN) {
      window.location.href = HOME_PAGE;
      return;
    }
  } catch (error) {
    window.location.href = SIGN_IN_PAGE;
    return;
  }
  const panel = document.getElementById("account-panel");
  document.getElementById("menu-toggle").addEventListener("click", function (event) {
    event.stopPropagation();
    panel.hidden = false;
    panel.classList.toggle("is-open");
  });
  document.getElementById("logout-btn").addEventListener("click", function () {
    logout().finally(function () { window.location.href = SIGN_IN_PAGE; });
  });
  try {
    await reloadAll();
  } catch (error) {
    showError(error.message);
  }
}

document.getElementById("admin-tabs").addEventListener("click", function (event) {
  const tab = event.target.closest(".item");
  if (!tab) {
    return;
  }
  showPanel(tab.dataset.panel);
});
document.getElementById("item-category-chips").addEventListener("click", function (event) {
  const chip = event.target.closest(".item");
  if (!chip) {
    return;
  }
  itemCategory = chip.dataset.category;
  itemTemperature = chip.dataset.temperature;
  document.querySelectorAll("#item-category-chips .item").forEach(function (item) {
    item.classList.toggle(CLASS_SELECTED, item === chip);
  });
});
document.getElementById("item-name").addEventListener("input", refreshItemButton);
document.getElementById("item-price").addEventListener("input", refreshItemButton);
itemBtn.addEventListener("click", function () {
  onCreateItemClicked().catch(function (error) { showError(error.message); });
});
document.getElementById("draft-btn").addEventListener("click", function () {
  onCreateMenuClicked(false).catch(function (error) { showError(error.message); });
});
document.getElementById("publish-btn").addEventListener("click", function () {
  onCreateMenuClicked(true).catch(function (error) { showError(error.message); });
});
document.getElementById("pick-image").addEventListener("click", function () {
  document.getElementById("image-file").click();
});
document.getElementById("image-file").addEventListener("change", function (event) {
  const file = event.target.files[0];
  if (!file) {
    return;
  }
  const reader = new FileReader();
  reader.onload = function () {
    const image = new Image();
    image.onload = function () {
      sourceImage = image;
      scale = 1;
      offsetX = 0;
      offsetY = 0;
      document.getElementById("image-scale").disabled = false;
      document.getElementById("image-scale").value = "1";
      drawPreview();
    };
    image.src = reader.result;
  };
  reader.readAsDataURL(file);
});
document.getElementById("image-scale").addEventListener("input", function (event) {
  scale = Number(event.target.value);
  drawPreview();
});
startAdminMenuPage();

document.getElementById("start-offset").addEventListener("click", function (event) {
  const chip = event.target.closest(".item");
  if (!chip) {
    return;
  }
  document.querySelectorAll("#start-offset .item").forEach(function (item) {
    item.classList.toggle("selected", item === chip);
  });
});
