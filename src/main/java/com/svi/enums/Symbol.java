package com.svi.enums;

public enum Symbol {
    X, O;

    public static boolean isValid(String value) {
        return "X".equals(value) || "O".equals(value);
    }
}