package com.svi.exception;

import com.svi.constant.Messages;
import com.svi.dto.response.MessageResponse;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Throwable> {
    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class.getName());
    private static final int MAX_CAUSE_DEPTH = 10;
    private static final String JSON_PACKAGE_PREFIX = "javax.json.";

    @Override
    public Response toResponse(Throwable t) {
        if (t instanceof VirtualMachineError) throw (VirtualMachineError) t;

        if (t instanceof ApiException) {
            ApiException e = (ApiException) t;
            if (e.getStatus() >= Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) {
                LOG.log(Level.SEVERE, "Request processing failed", e);
            } else {
                LOG.log(Level.FINE, "{0}: {1}", new Object[]{e.getClass().getSimpleName(), e.getMessage()});
            }
            return errorResponse(e.getStatus(), msgFor(e.getStatus()));
        }
        if (t instanceof ConstraintViolationException) {
            logViolations((ConstraintViolationException) t);
            return errorResponse(Response.Status.BAD_REQUEST.getStatusCode(), Messages.BAD_REQUEST);
        }
        if (t instanceof WebApplicationException) {
            int status = ((WebApplicationException) t).getResponse().getStatus();
            if (status >= Response.Status.BAD_REQUEST.getStatusCode()
                    && status < Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) {
                return errorResponse(status, msgFor(status));
            }
        }
        if (hasJsonCause(t)) {
            return errorResponse(Response.Status.BAD_REQUEST.getStatusCode(), Messages.BAD_REQUEST);
        }
        LOG.log(Level.SEVERE, "Unexpected exception", t);
        return errorResponse(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), Messages.SERVER_ERROR);
    }

    private static Response errorResponse(int status, String msg) {
        return Response.status(status)
                .entity(new MessageResponse(msg))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private static void logViolations(ConstraintViolationException e) {
        if (!LOG.isLoggable(Level.FINE)) return;
        for (ConstraintViolation<?> v : e.getConstraintViolations()) {
            LOG.log(Level.FINE, "Validation failed at {0}: {1}", new Object[]{v.getPropertyPath(), v.getMessage()});
        }
    }

    private static String msgFor(int status) {
        if (status == Response.Status.NOT_FOUND.getStatusCode()) return Messages.NOT_FOUND;
        if (status == Response.Status.METHOD_NOT_ALLOWED.getStatusCode()) return Messages.METHOD_NOT_ALLOWED;
        if (status == Response.Status.NOT_ACCEPTABLE.getStatusCode()
                || status == Response.Status.UNSUPPORTED_MEDIA_TYPE.getStatusCode()) {
            return Messages.UNSUPPORTED_MEDIA_TYPE;
        }
        if (status >= Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) return Messages.SERVER_ERROR;
        return Messages.BAD_REQUEST;
    }

    private static boolean hasJsonCause(Throwable t) {
        Throwable current = t;
        for (int depth = 0; current != null && depth < MAX_CAUSE_DEPTH; depth++) {
            if (current.getClass().getName().startsWith(JSON_PACKAGE_PREFIX)) return true;
            current = current.getCause();
        }
        return false;
    }
}
