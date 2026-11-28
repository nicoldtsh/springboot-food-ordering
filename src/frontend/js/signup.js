const MIN_PASSWORD_LENGTH = 8;
const PHONE_LENGTH = 8;

const form = document.getElementById("signup-form");
const phoneInput = document.getElementById("phone");
const passwordInput = document.getElementById("password");
const confirmInput = document.getElementById("confirm");
const submitButton = document.getElementById("submit-btn");
const alertBox = document.getElementById("alert-box");
const alertText = document.getElementById("alert");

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

function readConfirm() {
  return confirmInput.value;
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

function isConfirmMatched(password, confirm) {
  return password === confirm;
}

function canSubmit() {
  return hasValue(readPhone())
    && hasValue(readPassword())
    && hasValue(readConfirm());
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

function validateSignup() {
  if (!isPhoneValid(readPhone())) {
    return "電話需為 8 位數字。";
  }
  if (!isPasswordLongEnough(readPassword())) {
    return "密碼需包含最少 8 個字元。";
  }
  if (!isConfirmMatched(readPassword(), readConfirm())) {
    return "兩次密碼不一致。";
  }
  return "";
}

async function handleSubmit(event) {
  event.preventDefault();
  clearAlert();

  const message = validateSignup();
  if (message) {
    showAlert(message);
    return;
  }

  try {
    await register(readPhone(), readPassword());
    window.location.href = "./home.html";
  } catch (error) {
    showAlert(error.message || "建立帳戶失敗，請重試。");
  }
}

function bindSignupForm() {
  phoneInput.addEventListener("input", function () {
    restrictPhoneInput();
    updateSubmitState();
  });
  passwordInput.addEventListener("input", updateSubmitState);
  confirmInput.addEventListener("input", updateSubmitState);
  form.addEventListener("submit", handleSubmit);
  updateSubmitState();
}

bindSignupForm();
