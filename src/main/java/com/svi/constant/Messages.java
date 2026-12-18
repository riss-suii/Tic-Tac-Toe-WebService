package com.svi.constant;

public final class Messages {
    private Messages() {
    }

    public static final String SAVED = "Record saved.";
    public static final String FOUND = "Records found.";
    public static final String SERVICE_RUNNING = "Tic Tac Toe web service is running.";
    public static final String STATUS_UP = "UP";
    public static final String STATUS_DOWN = "DOWN";
    public static final String ROLL_STATUS_WAIT = "WAIT";
    public static final String ROLL_STATUS_GO = "GO";
    public static final String DICE_WAITING = "Waiting for the other player to press ROLL.";
    public static final String DICE_READY = "Both players pressed ROLL.";

    public static final String BAD_REQUEST = "Record could not be saved.";
    public static final String NOT_FOUND = "Record not found.";
    public static final String SERVER_ERROR = "The server ran into an unexpected exception.";
    public static final String METHOD_NOT_ALLOWED = "Method not allowed.";
    public static final String UNSUPPORTED_MEDIA_TYPE = "Unsupported media type.";
    public static final String STORAGE_UNAVAILABLE = "Records folder is not writable.";

    public static final String PLAYER_NOT_FOUND = "Player with id = %s is not found";
    public static final String GAME_NOT_FOUND = "Game with id = %s is not found";

    public static final String BODY_REQUIRED = "request body is required";
    public static final String GAME_ID_REQUIRED = "gameid is required";
    public static final String GAME_ID_INVALID = "gameid must be a UUID";
    public static final String PLAYER_ID_REQUIRED = "playerid is required";
    public static final String PLAYER_ID_INVALID = "playerid must be a UUID";
    public static final String PLAYER_NAME_REQUIRED = "playerName is required";
    public static final String PLAYER_NAME_INVALID = "playerName must be 1 to 50 characters with no commas";
    public static final String CELL_OCCUPIED = "location is already taken";
    public static final String SAME_IDS = "gameid and playerid must be different";
    public static final String SYMBOL_REQUIRED = "symbol is required";
    public static final String SYMBOL_INVALID = "symbol must be X or O";
    public static final String LOCATION_REQUIRED = "location is required";
    public static final String LOCATION_INVALID = "location must be 0 to 8";
    public static final String DATE_SAVE_REQUIRED = "datesave is required";
    public static final String DATE_SAVE_INVALID = "datesave must be yyyy-MM-dd HH:mm:ss";
    public static final String PATH_GAME_ID_INVALID = "gameId must be a UUID";
    public static final String PATH_PLAYER_ID_INVALID = "playerId must be a UUID";
    public static final String GAME_KEY_REQUIRED = "key is required";
    public static final String GAME_KEY_INVALID = "key must be 3 to 16 letters or numbers";
    public static final String ROUND_REQUIRED = "round is required";
    public static final String ROUND_INVALID = "round must be 1 to 100000";

    public static final String UNABLE_TO_SAVE_MOVE = "Unable to save move";
    public static final String UNABLE_TO_READ_RECORDS = "Unable to read records";
    public static final String PROPERTY_NOT_CONFIGURED = "%s is not configured";
    public static final String CANNOT_READ_RESOURCE = "Cannot read %s";
}
