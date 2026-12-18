# Tic Tac Toe Web Service

A Jakarta EE 8 (JAX-RS, `javax.*` namespace) REST service that records tic-tac-toe moves and syncs the dice roll
in 2-player games. Every game is stored as one text file, so no database is needed.

The game's frontend is a separate project; it calls this service at
`http://<host>:8080/tictactoeserver/api/v1`.

## Run

Java 8+ is required, with `JAVA_HOME` set to the JDK. The Maven Wrapper is included.

```
./mvnw clean package payara-micro:start
```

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
| GET | `/games/{gameid}` | Moves of a game, oldest first |
| GET | `/players/{playerid}/games` | Games a player took part in, oldest first |
| POST | `/dice/roll` | Press ROLL for a key and round; `WAIT` until both players pressed, then `GO` with a shared start time |
| POST | `/signals/rematch/{key}` | Record that a player wants a rematch, and return the signals for that key and round |
| POST | `/signals/leave/{key}` | Record that a player left, and return the signals for that key and round |
| GET | `/signals/{key}?round=n` | Read the rematch and leave signals for a key and round |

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

### Dice roll sync

For 2-player games while they are happening. State is kept in memory only
(a restart clears it) and nothing is written to the records files. The sync
is per room `key` and `round`, so the next round starts fresh.

Each player sends `POST /dice/roll` when they press ROLL, and keeps sending
the same request (about every 200 ms) until both players have pressed:

```json
{ "key": "MARIO1", "tile": "X", "round": 1 }
```

`key` is the shared room key (3-16 letters or numbers, matched case-insensitively
and echoed back in uppercase), `tile` is `X` or `O`, and `round` is 1 to 100000
(the next round starts fresh). A missing key, a tile other than `X`/`O`, or a
round outside that range is a `400`. The first player gets:

```json
{ "msg": "Waiting for the other player to press ROLL.", "key": "MARIO1", "tile": "X", "round": 1,
  "status": "WAIT", "xReady": true, "oReady": false, "delayMs": 0, "startAt": 0 }
```

Once the second player presses, both players get `GO`. `startAt` (epoch
milliseconds, `0` while waiting) is set once, about 1200 ms after the second
press, and never moves on later calls; `delayMs` is how long the caller should still wait
from when it received the reply. Both screens start their dice animation
after that delay, so the rolls begin together.

Expired syncs are removed: a waiting state after 10 minutes without a call,
and a `GO` state 60 seconds after `startAt`.

### Rematch and leave signals

The history service can also carry the two signals the game needs after a
round: a player wants a rematch, or a player left. They are explicit calls,
not inferred from the board, and they have no other side effects: nothing is
written to the records files, no game or board state is changed, and reading
them does not clear them. State is in memory only (a restart clears it), per
key and round, and is removed after 10 minutes without a call.

A player sends `POST /signals/rematch/{key}` or `POST /signals/leave/{key}` with:

```json
{ "playerid": "0b9f5c1e-6d3a-4e5b-8a77-3c2d1e0f9a10", "round": 1 }
```

Both answer with the full signal state for that key and round, so a caller
can see at once whether the other player already answered:

```json
{ "msg": "Signal saved.", "key": "MARIO1", "round": 1,
  "rematch": ["0b9f5c1e-6d3a-4e5b-8a77-3c2d1e0f9a10"], "leave": [] }
```

`GET /signals/{key}?round=1` returns the same shape with `"msg": "Signals found."`
(and empty lists when nobody signaled). Signaling twice is idempotent: a
player appears once in each list. `key` is 3-16 letters or numbers (matched
case-insensitively), `playerid` is a UUID, and `round` is 1 to 100000.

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
player ids, saves moves, reads them back, covers the validation, 404 and CORS cases, and checks the dice
roll sync (X waits, O releases GO, and a repeat call keeps the same `startAt`). Change the
`baseUrl` collection variable if your context root differs.

## Project layout

```
com.svi
  Main
  config/      AppConfig, ConfigProducer, ContextInitializer, CorsFilter
  constant/    Messages, ErrorResponses, Limits
  controller/  GameController, PlayerController, HealthController, DiceRollController, SignalController
  service/     GameService, PlayerService, HealthService, DiceRollService, SignalService (interfaces)
  service/impl GameServiceImpl, PlayerServiceImpl, HealthServiceImpl, DiceRollServiceImpl, SignalServiceImpl
  repository/  MoveRepository, FlatFileMoveRepository
  dto/         request/SaveMoveRequest, request/DiceRollRequest, response/*
  mapper/      MoveMapper
  model/       Move
  exception/   ApiException, InvalidRequestException, RecordNotFoundException,
               ApiExceptionMapper, ConstraintViolationMapper, WebApplicationExceptionMapper,
               ProcessingExceptionMapper, UnexpectedExceptionMapper
  utils/       FlatFileUtil, MoveValidator, MoveOrdering, Patterns
```
