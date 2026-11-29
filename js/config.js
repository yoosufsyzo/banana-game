/*
 * Banana Game – config.js
 * All game settings in ONE place, so they are easy to find and change.
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */

const CONFIG = {
  // Marc Conrad's Banana API (third-party web service). Returns JSON: { question, solution }
  BANANA_API_URL: "https://marcconrad.com/uob/banana/api.php",

  // How many times we try the Banana API before showing an error
  MAX_API_RETRIES: 3,

  // true  = use the temporary "fake" backend inside the browser (backend.js → MockBackend)
  // false = talk to the real Java backend at BACKEND_URL
  USE_MOCK_BACKEND: false,
  BACKEND_URL: "http://127.0.0.1:8080/api",
  // Public Google OAuth Client ID (it is not a secret). Needed for "Sign in with Google".
  GOOGLE_CLIENT_ID: "1043319707373-ujacl8cto9kd8qok68qa9a0urjih9ark.apps.googleusercontent.com",

  // The three difficulty levels.
  // puzzles = how many puzzles one game has. The game ends after that many puzzles,
  // or earlier if the player runs out of lives.
  LEVELS: {
    EASY:   { name: "Easy",   seconds: 60, lives: 5, points: 10, puzzles: 10 },
    MEDIUM: { name: "Medium", seconds: 45, lives: 3, points: 20, puzzles: 10 },
    HARD:   { name: "Hard",   seconds: 30, lives: 3, points: 30, puzzles: 10 },
  },

  // Timer turns red when this many seconds are left
  WARNING_SECONDS: 10,
};
