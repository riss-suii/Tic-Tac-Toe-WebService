# Tic Tac Toe Web Service

A Jakarta EE (JAX-RS) REST service that records tic-tac-toe moves. Every game is stored as one
text file, so no database is needed.

This WAR is also connected to the Super Mario Tic-Tac-Toe frontend
(`Tic-Tac-Toe-with-history`): the game's `index.html`, `css/`, `js/` and `assets/` are copied
into `src/main/webapp`, so one deploy serves the game, this history API and the live
multiplayer board (`com.svi.servlet.MultiplayerServlet`). The frontend detects that it is
being served from this WAR (path under `/tictactoeserver/`) and then uses same-origin
`/tictactoeserver/api/v1` (history) and `/tictactoeserver/multiplayer` (2-player), on
whatever host/port the page was opened from. Served separately (any static server), it
uses `http://<page host>:8080/tictactoeserver/api/v1` for history and
`http://<page host>:8080/tictactoeserver/multiplayer` for 2-player, so this WAR only has
to be deployed on 8080. (The old course servlet remains usable by setting `SERVER_URL`
in the frontend's `js/utils/config.js`.)

After editing the frontend folder, refresh the copies here with
`powershell -ExecutionPolicy Bypass -File .\sync-frontend.ps1` (or `-Frontend <path>`),
then rebuild.

## Run

Java 8+ is required, with `JAVA_HOME` set to the JDK. The Maven Wrapper is included.

```
./mvnw clean package payara-micro:start
```

Open the game at `http://localhost:8080/tictactoeserver/index.html` (name the page
explicitly: the game's assets are relative paths). On the same Wi-Fi, another device can
open `http://<this PC's IP>:8080/tictactoeserver/index.html` for a 2-player game.

The context root is `/tictactoeserver` in both deployment modes —
`src/main/webapp/WEB-INF/glassfish-web.xml` for a standalone Payara deploy, and the
Payara Micro `contextRoot` in `pom.xml` for the command above — so the API is at
`http://localhost:8080/tictactoeserver/api/v1`. Check it with `GET /api/v1/health`.

## Configuration

Settings are in `src/main/resources/application.properties`. Each setting can be overridden by a JVM system property, an environment variable, or a `<context-param>` in `WEB-INF/web.xml`. The precedence is system property, environment variable, context parameter, then this file.

| Key | Default | Meaning |
|---|---|---|
| `records.path` | `records` | Folder holding the game files. A relative path is resolved against the Payara domain folder (the working directory outside Payara). |
| `cors.allowed.origin` | `http://localhost:8080,http://localhost:5500,http://127.0.0.1:5500` | Comma-separated origins allowed to call the service from another origin. `*` is ignored. |

## Endpoints

Base path `/api/v1`. All bodies are JSON.

| Method | Path | Description |
|---|---|---|
| GET | `/health` | `200` with `status: UP`, or `503` with `status: DOWN` if the records folder is not writable |
| POST | `/games/save` | Save a move. `200` on success |
| GET | `/games` | List the ids of all games |
| GET | `/games/{gameid}` | Moves of a game, in the order they were saved |
| GET | `/games/{gameid}/result` | `X`, `O`, `DRAW` or `IN_PROGRESS` |
| GET | `/players` | List the ids of all players |
| GET | `/players/{playerid}/games` | Games a player took part in |
| GET | `/players/{playerid}/moves` | Every move a player made |

### Live multiplayer (`MultiplayerServlet`)

For 2-player games while they are happening. All `GET`, plain-text replies, games kept
in memory only. Base path `/multiplayer` (next to `/api/v1`).

| Path | Parameters | Reply |
|---|---|---|
| `/multiplayer/createGame` | `key` | `X` for the first player, `O` for the second, `[GAME ALREADY STARTED]` for later callers |
| `/multiplayer/check` | `key` | `true` once the game has two players |
| `/multiplayer/board` | `key` | The board, e.g. `X::O::::::` (each tile followed by `:`), or `[GAME NOT YET STARTED]` |
| `/multiplayer/move` | `key`, `tile`, `y`, `x` | `OK`, or `[TAKEN]` if the cell is occupied |
| `/multiplayer/roll` | `key`, `tile` | Dice-roll sync: `WAIT` until both players pressed ROLL, then `GO:<ms remaining>` so both animations start together |
| `/multiplayer/reset` | `key` | Removes the game; always `OK` |

Save-move body:

```json
{
  "gameid": "8f14e45f-ceea-4f7a-9d0b-1f3a8f0c2a11",
  "playerid": "0b9f5c1e-6d3a-4e5b-8a77-3c2d1e0f9a10",
  "playerName": "Chariss",
  "symbol": "X",
  "location": 4,
  "datesave": "2026-12-16 06:30:00"
}
```

`gameid` and `playerid` are UUIDs, `playerName` is 1-50 characters without commas, `symbol` is `X` or `O`, `location` is the cell `0`-`8`
(left to right, top to bottom) and `datesave` is `yyyy-MM-dd HH:mm:ss`.

### Validation and errors

The request body is checked with Bean Validation (`@NotNull`, `@Valid`, `@Pattern`, `@Min`, `@Max`), path
ids are checked with `@Pattern`, and the service checks what annotations cannot: impossible dates, matching ids and occupied cells (400).
Failures return a JSON body with a fixed message; details go to the server log.

| Status | `msg` |
|---|---|
| 400 | `Record could not be saved.` |
| 404 | `Record not found.` |
| 405 | `Method not allowed.` |
| 415 | `Unsupported media type.` |
| 500 | `The server ran into an unexpected exception.` |

The service is a record keeper: it validates the shape of a move but does not enforce the rules of the
game such as turn order. It does reject a move on an occupied cell.

## Storage format

Both kinds of file sit directly in the `records.path` folder.

| File | Contents |
|---|---|
| `<gameid>.txt` | One move per line: `gameid,playerid,playerName,symbol,location,datesave` |
| `<playerid>.txt` | One game id per line, each listed once |

Writes are synchronised, and a damaged line is skipped (and logged).

## Postman

Import `postman/TicTacToe.postman_collection.json` (Collection v2.1) and run it. It generates its own game and
player ids, saves a move, reads it back and covers the validation, 404 and CORS preflight cases. Change the
`baseUrl` collection variable if your context root differs.

## Project layout

```
com.svi
  Main
  config/      AppConfig, ConfigProducer, ContextInitializer, CorsFilter
  constant/    Messages
  controller/  GameController, PlayerController, HealthController
  servlet/     MultiplayerServlet (live 2-player board, /multiplayer/*)
  service/     service interfaces (implementations in service/impl)
  repository/  MoveRepository, FlatFileMoveRepository
  dto/         request/SaveMoveRequest, response/*
  mapper/      MoveMapper
  model/       Move
  exception/   ApiException, InvalidRequestException, RecordNotFoundException,
               GlobalExceptionHandler, ConstraintViolationMapper
  utils/       FlatFileUtil, GameResult, MoveValidator, Patterns
```
