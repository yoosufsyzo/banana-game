/*
 * Banana Game – auth.js
 * VIRTUAL IDENTITY: login, register and logout forms, and "Sign in with Google".
 * EVENTS: each form and button gets an event listener.
 *
 * Sign-up has 2 steps:
 *   1. type your details → "Send verification code" → a 6-digit code is emailed to you
 *   2. type the code → "Create account" → you go to the login page (you are not logged in yet)
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */

function setupAuthEvents() {
  const loginForm = document.getElementById("login-form");
  const registerForm = document.getElementById("register-form");

  // Switch between the two forms
  document.getElementById("show-register").addEventListener("click", (event) => {
    event.preventDefault();
    showRegisterForm();
  });

  document.getElementById("show-login").addEventListener("click", (event) => {
    event.preventDefault();
    showLoginForm();
  });

  // LOGIN: runs when the login form is submitted (button click or Enter key)
  loginForm.addEventListener("submit", async (event) => {
    event.preventDefault(); // stop the browser from reloading the page

    const username = loginForm.username.value.trim();
    const password = loginForm.password.value;

    if (!username || !password) {
      showAuthMessage("Please enter your username and password.");
      return;
    }

    try {
      const user = await Backend.login(username, password);
      loginForm.reset();
      hideAuthMessage();
      onLoggedIn(user); // in main.js
    } catch (error) {
      showAuthMessage(error.message);
    }
  });

  // REGISTER: runs for step 1 (send the code) and step 2 (create the account)
  registerForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const username = registerForm.username.value.trim();
    const email = registerForm.email.value.trim();
    const password = registerForm.password.value;
    const confirm = registerForm.confirm.value;

    const problem = validateRegistration(username, email, password, confirm);
    if (problem) {
      showAuthMessage(problem);
      return;
    }

    // STEP 1: no code asked for yet → email one
    if (!isCodeStep()) {
      await sendVerificationCode(email);
      return;
    }

    // STEP 2: the code box is showing → check it and create the account
    const code = registerForm.code.value.trim();
    if (!/^[0-9]{6}$/.test(code)) {
      showAuthMessage("Please enter the 6-digit code from your email.");
      return;
    }

    try {
      await Backend.register(username, email, password, code);
      registerForm.reset();
      setCodeStep(false);
      showLoginForm();
      showAuthMessage("Your account is ready. Now log in with your username and password.", "info");
    } catch (error) {
      showAuthMessage(error.message);
    }
  });

  // "Send me a new code" link under the code box
  document.getElementById("resend-code").addEventListener("click", async (event) => {
    event.preventDefault();
    const email = registerForm.email.value.trim();
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      showAuthMessage("Please enter a valid email address.");
      return;
    }
    await sendVerificationCode(email);
  });

  // If the player changes the email, the old code no longer applies: go back to step 1
  registerForm.email.addEventListener("input", () => setCodeStep(false));

  // LOGOUT
  document.getElementById("logout-btn").addEventListener("click", async () => {
    quitGame(); // stop a running game, if there is one (game.js)
    await Backend.logout();
    document.getElementById("topbar").classList.add("hidden");
    showLoginForm(); // always come back to the login form
    showScreen("login-screen");
  });
}

// Step 1 of sign-up: ask the server to email a code, then show the code box
async function sendVerificationCode(email) {
  try {
    await Backend.sendCode(email);
    setCodeStep(true);
    showAuthMessage("We sent a 6-digit code to " + email + ". It expires in 5 minutes.", "info");
  } catch (error) {
    showAuthMessage(error.message);
  }
}

// Shows the code box and changes the button text (true), or goes back to step 1 (false)
function setCodeStep(on) {
  const registerForm = document.getElementById("register-form");
  registerForm.dataset.step = on ? "code" : "email";
  document.getElementById("code-box").classList.toggle("hidden", !on);
  document.getElementById("register-btn").textContent = on ? "Create account" : "Send verification code";
}

function isCodeStep() {
  return document.getElementById("register-form").dataset.step === "code";
}

function showRegisterForm() {
  document.getElementById("login-form").classList.add("hidden");
  document.getElementById("register-form").classList.remove("hidden");
  hideAuthMessage();
}

function showLoginForm() {
  setCodeStep(false);
  document.getElementById("register-form").classList.add("hidden");
  document.getElementById("login-form").classList.remove("hidden");
}

// GOOGLE: Google's script (index.html) calls this once it has loaded.
// Google draws the "Sign in with Google" button inside #google-btn.
function initGoogleSignIn() {
  if (!window.google || !google.accounts) {
    showAuthMessage("Google sign-in could not load. Check your internet connection.");
    return;
  }
  google.accounts.id.initialize({
    client_id: CONFIG.GOOGLE_CLIENT_ID,
    callback: handleGoogleCredential, // called when the player picks a Google account
  });
  google.accounts.id.renderButton(document.getElementById("google-btn"), {
    theme: "outline",
    size: "large",
    text: "continue_with",
  });
}

// Google gives us an ID token. We send it to our backend, which checks it with Google.
async function handleGoogleCredential(response) {
  try {
    const user = await Backend.googleLogin(response.credential);
    hideAuthMessage();
    onLoggedIn(user); // in main.js
  } catch (error) {
    showAuthMessage(error.message);
  }
}

// Returns an error message, or null if everything is fine
function validateRegistration(username, email, password, confirm) {
  if (!/^[A-Za-z0-9_]{3,20}$/.test(username)) {
    return "Username must be 3–20 characters: letters, numbers or _.";
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    return "Please enter a valid email address.";
  }
  if (password.length < 8) {
    return "Password must be at least 8 characters.";
  }
  if (password !== confirm) {
    return "Passwords do not match.";
  }
  return null;
}

function showAuthMessage(text, type = "error") {
  const box = document.getElementById("auth-message");
  box.textContent = text;
  box.className = "message " + type;
}

function hideAuthMessage() {
  document.getElementById("auth-message").className = "message hidden";
}
