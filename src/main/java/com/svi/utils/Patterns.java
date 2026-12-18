package com.svi.utils;

public final class Patterns {
    public static final String UUID = "(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";
    public static final String SYMBOL = "[XO]";
    public static final String LOCATION = "[0-8]";
    public static final String GAME_KEY = "[A-Za-z0-9]{3,16}";
    public static final String DATE_TIME = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";
    public static final String PLAYER_NAME = "(?=.*\\S)[^,\\p{Cntrl}]{1,50}";

    private Patterns() {
    }
}
