package com.svi.constant;

import com.svi.dto.response.MessageResponse;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

public final class ErrorResponses {
    private ErrorResponses() {
    }

    public static Response of(int status, String msg) {
        return Response.status(status)
                .entity(new MessageResponse(msg))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    public static String msgFor(int status) {
        if (status == Response.Status.NOT_FOUND.getStatusCode()) return Messages.NOT_FOUND;
        if (status == Response.Status.METHOD_NOT_ALLOWED.getStatusCode()) return Messages.METHOD_NOT_ALLOWED;
        if (status == Response.Status.NOT_ACCEPTABLE.getStatusCode()
                || status == Response.Status.UNSUPPORTED_MEDIA_TYPE.getStatusCode()) {
            return Messages.UNSUPPORTED_MEDIA_TYPE;
        }
        if (status >= Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) return Messages.SERVER_ERROR;
        return Messages.BAD_REQUEST;
    }
}
