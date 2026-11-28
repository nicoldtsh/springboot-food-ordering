const MIN_PASSWORD_LENGTH = 8;
const PHONE_LENGTH = 8;

const form = document.getElementById("signin-form");
const phoneInput = document.getElementById("phone");
const passwordInput = document.getElementById("password");
const submitButton = document.getElementById("submit-btn");
const alertBox = document.getElementById("alert-box");
const alertText = document.getElementById("alert");
const togglePasswordButton = document.getElementById("toggle-password");

function readPhone() {
  return phoneInput.value.trim();
}

function keepOnlyPhoneDigits(rawPhone) {
  return rawPhone.replace(/\D/g, "").slice(0, PHONE_LENGTH);
}

function restrictPhoneInput() {
  const digits = keepOnlyPhoneDigits(phoneInput.value);
  if (phoneInput.value !== digits) {
    phoneInput.value = digits;
  }
}

function readPassword() {
  return passwordInput.value;
}

function hasValue(value) {
  return value.length > 0;
}

function isPhoneValid(phone) {
  return phone.length === PHONE_LENGTH;
}

function isPasswordLongEnough(password) {
  return password.length >= MIN_PASSWORD_LENGTH;
}

function canSubmit() {
  return hasValue(readPhone()) && hasValue(readPassword());
}

function updateSubmitState() {
  submitButton.disabled = !canSubmit();
}

function showAlert(message) {
  alertText.textContent = message;
  alertBox.hidden = false;
}

function clearAlert() {
  alertText.textContent = "";
  alertBox.hidden = true;
}

function togglePasswordVisibility() {
  const isHidden = passwordInput.type === "password";
  passwordInput.type = isHidden ? "text" : "password";
  togglePasswordButton.setAttribute("aria-label", isHidden ? "隱藏密碼" : "顯示密碼");
}

function validateSignin() {
  if (!isPhoneValid(readPhone())) {
    return "電話需為 8 位數字。";
  }
  if (!isPasswordLongEnough(readPassword())) {
    return "密碼需包含最少 8 個字元。";
  }
  return "";
}

async function handleSubmit(event) {
  event.preventDefault();
  clearAlert();

  const message = validateSignin();
  if (message) {
    showAlert(message);
    return;
  }

  try {
    await login(readPhone(), readPassword());
    const account = await me();
    const landing = { KITCHEN: "./kitchen.html", ADMIN: "./admin-menu.html" };
    window.location.href = landing[account.role] || "./menu.html";
  } catch (error) {
    showAlert(error.message || "電話或密碼不正確，請重試。");
  }
}

function bindSigninForm() {
  phoneInput.addEventListener("input", function () {
    restrictPhoneInput();
    updateSubmitState();
  });
  passwordInput.addEventListener("input", updateSubmitState);
  togglePasswordButton.addEventListener("click", togglePasswordVisibility);
  form.addEventListener("submit", handleSubmit);
  updateSubmitState();
}

bindSigninForm();
