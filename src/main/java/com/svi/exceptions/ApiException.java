package com.svi.exceptions;

public abstract class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;

    protected ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
