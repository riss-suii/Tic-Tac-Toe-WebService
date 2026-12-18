package com.svi.exception;

import com.svi.constant.ErrorResponses;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<ApiException> {
    private static final Logger LOG = Logger.getLogger(ApiExceptionMapper.class.getName());

    @Override
    public Response toResponse(ApiException e) {
        if (e.getStatus() >= Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) {
            LOG.log(Level.SEVERE, "Request processing failed", e);
        } else {
            LOG.log(Level.FINE, "{0}: {1}", new Object[]{e.getClass().getSimpleName(), e.getMessage()});
        }
        return ErrorResponses.of(e.getStatus(), ErrorResponses.msgFor(e.getStatus()));
    }
}
