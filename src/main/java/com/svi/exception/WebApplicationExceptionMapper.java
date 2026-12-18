package com.svi.exception;

import com.svi.constant.ErrorResponses;
import com.svi.constant.Messages;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {
    private static final Logger LOG = Logger.getLogger(WebApplicationExceptionMapper.class.getName());

    @Override
    public Response toResponse(WebApplicationException e) {
        int status = e.getResponse().getStatus();
        if (status >= Response.Status.BAD_REQUEST.getStatusCode()
                && status < Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) {
            return ErrorResponses.of(status, ErrorResponses.msgFor(status));
        }
        LOG.log(Level.SEVERE, "Unexpected exception", e);
        return ErrorResponses.of(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), Messages.SERVER_ERROR);
    }
}
