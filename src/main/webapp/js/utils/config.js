export const CONFIG = {
  SERVER_PORT: 8080,
  // Full multiplayer base override. Leave empty to use the web service WAR's own
  // servlet: same-origin when served by the WAR, else <page host>:8080 +
  // MULTIPLAYER_PATH below. Set this to the course servlet's address
  // (http://<host>:8080/TicTacToe/tictactoeserver) to use that instead.
  SERVER_URL: "",

  // Game history web service. Leave HISTORY_URL empty to use <page host>:8080 + HISTORY_PATH
  HISTORY_URL: "",
  HISTORY_PATH: "/tictactoeserver/api/v1",
  // Multiplayer servlet inside the history web service WAR (see MultiplayerServlet).
  // Used only when this page is served by that WAR itself (path under /tictactoeserver/);
  // a separately served page keeps using the course servlet at SERVER_APP below.
  MULTIPLAYER_PATH: "/tictactoeserver/multiplayer",
  // One player id per character, so every browser sees the same history
  PLAYER_IDS: {
    MARIO: "3f0b6a52-1c1e-4b7a-9a51-5d2f0c8e1a01",
    LUIGI: "3f0b6a52-1c1e-4b7a-9a51-5d2f0c8e1a02",
    BOWSER: "3f0b6a52-1c1e-4b7a-9a51-5d2f0c8e1a03"
  },

  POLL_MS: 1000, // how often each tab checks the shared game for updates
  MISS_LIMIT: 3, // missed checks in a row before we decide the game is gone
  REQUEST_TIMEOUT_MS: 5000, // a request to the server that takes longer than this counts as failed
  SIBLING_GRACE_MS: 3500, // a duplicate tab of the same player closed this long ago (not just a refresh) -> end the game
  SIBLING_TIMEOUT_MS: 8000, // a duplicate tab went silent this long (crash, no close event) -> end the game
  SLEEP_GAP_MS: 5000, // a gap this long between two ticks means the computer slept: forget old observations
  DICE_SPIN_MS: 1100,
  DICE_STEP_MS: 2000, // one roll: tumble + a moment to read the numbers
  DICE_END_MS: 1600, // "X goes first!" pause after the last roll
  ROLL_SYNC_POLL_MS: 200, // after pressing ROLL, how often to check whether the opponent pressed too
  ROLL_SYNC_TIMEOUT_MS: 60000, // give up waiting for the opponent's ROLL after this long and roll anyway
  BOT_DELAY_MS: 800,
  BOT_MISTAKE_RATE: 0.3, // chance (0-1) that Bowser plays a random move, so he can be beaten. 0 = never errs

  KEY_LENGTH: 6,
  KEY_PATTERN: /^[A-Z0-9]{3,16}$/ // the lobby input only lets letters and numbers through
};
