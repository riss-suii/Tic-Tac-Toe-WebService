package com.svi.exceptions;

public class RecordNotFound extends ApiException {

    private static final long serialVersionUID = 1L;

    public RecordNotFound(String message) {
        super(404, message);
    }
}
