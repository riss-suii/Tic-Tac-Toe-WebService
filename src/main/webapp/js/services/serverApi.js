import { CONFIG } from "../utils/config.js";

// Replies of the servlet that the game 
// 
const REPLY = {
  NOT_STARTED: "[GAME NOT YET STARTED]",
  ALREADY_STARTED: "[GAME ALREADY STARTED]",
  TAKEN: "[TAKEN]"
};

// The only endpoints the game uses (all GET, under <base>/):
//   createGame?key                      "X" for the first player, "O" for the second
//   move?key&tile&y&x                   add a move
//   reset?key                           remove the game
//   check?key                           "true" once the game has both players
//   board?key                           the board, e.g. "X::O::::::"
//   roll?key&tile                       dice sync: "WAIT", or "GO:<ms>" once both players pressed ROLL
export class ServerApi {
  constructor(base = ServerApi.defaultBase()) {
    this.base = base.replace(/\/$/, "");
  }

  // The multiplayer servlet lives in the TicTacToe web service WAR. Served by
  // that WAR itself it is on the same origin (relative path, so it also works
  // via the PC's IP/other port); served separately (e.g. a static file server),
  // it is on the page's host at SERVER_PORT. Set SERVER_URL in config.js to use
  // a different servlet instead (e.g. the course servlet).
  static defaultBase() {
    if (CONFIG.SERVER_URL) return CONFIG.SERVER_URL;
    if (window.location.pathname.split("/")[1] === "tictactoeserver") return CONFIG.MULTIPLAYER_PATH;
    const { protocol, hostname, port } = window.location;
    if (port === String(CONFIG.SERVER_PORT)) return CONFIG.MULTIPLAYER_PATH;
    return protocol + "//" + (hostname || "localhost") + ":" + CONFIG.SERVER_PORT + CONFIG.MULTIPLAYER_PATH;
  }

  // A request that hangs is cut off after REQUEST_TIMEOUT_MS, so one lost reply can't
  // block the polling for good. With ignoreStatus, an error status is not a failure
  // (some servlets answer one for an unknown key); only a dead network still throws.
  async call(action, params, ignoreStatus = false) {
    let response;
    try {
      response = await fetch(this.base + "/" + action + "?" + new URLSearchParams(params), {
        cache: "no-store",
        signal: AbortSignal.timeout(CONFIG.REQUEST_TIMEOUT_MS)
      });
    } catch {
      throw new Error("CANNOT REACH THE GAME SERVER. IS PAYARA RUNNING?");
    }
    if (!response.ok) {
      if (ignoreStatus) return "";
      throw new Error("SERVER ERROR " + response.status + " ON " + action.toUpperCase());
    }
    return (await response.text()).trim();
  }

  // Take a seat in the game: the first caller creates it and gets X, the second one gets O
  async createGame(key) {
    const reply = await this.call("createGame", { key });
    if (reply === "X" || reply === "O") return { ok: true, tile: reply };
    if (reply === REPLY.ALREADY_STARTED) return { ok: false, full: true };
    throw new Error("UNEXPECTED SERVER REPLY: " + reply);
  }

  // true once both players are in. A waiting game and no game both answer false.
  async check(key) {
    return (await this.call("check", { key })) === "true";
  }

  // The board comes as "X::O::::::": each tile followed by ":", row by row
  async board(key) {
    const reply = await this.call("board", { key });
    if (reply === REPLY.NOT_STARTED) throw new Error("GAME NOT YET STARTED");
    const cells = reply.split(":").slice(0, 9);
    if (cells.length !== 9) throw new Error("UNEXPECTED BOARD FROM SERVER: " + reply);
    return cells.map((cell) => {
      const tile = cell.trim().toUpperCase();
      return tile === "X" || tile === "O" ? tile : null;
    });
  }

  async move(key, tile, y, x) {
    const reply = await this.call("move", { key, tile, y, x });
    if (reply === REPLY.TAKEN) throw new Error("BLOCK ALREADY TAKEN");
  }

  // Dice-roll sync: tell the server this player pressed ROLL. "WAIT" until the
  // opponent has pressed too, then "GO:<ms>" with how long to wait before both
  // animations start together. Throws on servlets without this endpoint, so the
  // caller can fall back to rolling locally right away.
  async roll(key, tile) {
    const reply = await this.call("roll", { key, tile });
    if (reply === "WAIT") return { go: false };
    if (reply.startsWith("GO:")) {
      const delayMs = parseInt(reply.slice(3), 10);
      if (Number.isFinite(delayMs)) return { go: true, delayMs: Math.max(0, delayMs) };
    }
    throw new Error("UNEXPECTED SERVER REPLY: " + reply);
  }

  // Removing a game that doesn't exist is not an error
  async reset(key) {
    await this.call("reset", { key }, true);
  }
}
