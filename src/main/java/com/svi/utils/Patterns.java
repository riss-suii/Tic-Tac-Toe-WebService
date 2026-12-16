package com.svi.utils;

public final class Patterns {
    public static final String UUID = "(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";
    public static final String SYMBOL = "[XO]";
    public static final String DATE_TIME = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";
    /** No commas or control characters: either would break the record format. */
    public static final String PLAYER_NAME = "(?=.*\\S)[^,\\p{Cntrl}]{1,50}";
    private Patterns() { }
}
