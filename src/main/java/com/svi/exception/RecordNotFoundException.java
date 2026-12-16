package com.svi.exception;

public class RecordNotFoundException extends ApiException {

    private static final long serialVersionUID = 1L;

    public RecordNotFoundException(String message) {
        super(404, message);
    }
}
