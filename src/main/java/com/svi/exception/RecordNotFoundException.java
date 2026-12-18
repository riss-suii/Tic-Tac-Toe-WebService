package com.svi.exception;

import javax.ws.rs.core.Response;

public class RecordNotFoundException extends ApiException {
    private static final long serialVersionUID = 1L;

    public RecordNotFoundException(String message) {
        super(Response.Status.NOT_FOUND.getStatusCode(), message);
    }
}
