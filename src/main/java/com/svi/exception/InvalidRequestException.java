package com.svi.exception;

import javax.ws.rs.core.Response;

public class InvalidRequestException extends ApiException {
    private static final long serialVersionUID = 1L;
    public InvalidRequestException(String message) { super(Response.Status.BAD_REQUEST.getStatusCode(), message); }
}
