package com.svi.exception;

import com.svi.constant.ErrorResponses;
import com.svi.constant.Messages;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {
    private static final Logger LOG = Logger.getLogger(ConstraintViolationMapper.class.getName());

    @Override
    public Response toResponse(ConstraintViolationException e) {
        if (LOG.isLoggable(Level.FINE)) {
            for (ConstraintViolation<?> v : e.getConstraintViolations()) {
                LOG.log(Level.FINE, "Validation failed at {0}: {1}", new Object[]{v.getPropertyPath(), v.getMessage()});
            }
        }
        return ErrorResponses.of(Response.Status.BAD_REQUEST.getStatusCode(), Messages.BAD_REQUEST);
    }
}
