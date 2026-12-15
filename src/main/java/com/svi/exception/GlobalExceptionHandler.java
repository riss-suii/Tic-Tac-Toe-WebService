package com.svi.exception;

import com.svi.dto.response.MessageResponse;
import com.svi.utils.Messages;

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

    public static final class Outcome {
        private final int status;
        private final String msg;

        Outcome(int status, String msg) {
            this.status = status;
            this.msg = msg;
        }

        public int getStatus() { return status; }
        public String getMsg() { return msg; }
    }

    @Override
    public Response toResponse(Throwable t) {
        Outcome outcome = resolve(t);
        return Response.status(outcome.getStatus())
                .entity(new MessageResponse(outcome.getMsg()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    public static Outcome resolve(Throwable t) {
        if (t instanceof VirtualMachineError) throw (VirtualMachineError) t;

        if (t instanceof ApiException) {
            ApiException e = (ApiException) t;
            if (e.getStatus() >= 500) {
                LOG.log(Level.SEVERE, "Request processing failed", e);
            } else {
                LOG.log(Level.FINE, "{0}: {1}", new Object[]{e.getClass().getSimpleName(), e.getMessage()});
            }
            return new Outcome(e.getStatus(), msgFor(e.getStatus()));
        }
        if (t instanceof ConstraintViolationException) {
            logViolations((ConstraintViolationException) t);
            return new Outcome(400, Messages.RECORD_NOT_SAVED);
        }
        if (t instanceof WebApplicationException) {
            int status = ((WebApplicationException) t).getResponse().getStatus();
            if (status >= 400 && status < 500) return new Outcome(status, msgFor(status));
        }
        if (hasJsonCause(t)) {
            return new Outcome(400, Messages.RECORD_NOT_SAVED);
        }
        LOG.log(Level.SEVERE, "Unexpected exception", t);
        return new Outcome(500, Messages.SERVER_ERROR);
    }

    private static void logViolations(ConstraintViolationException e) {
        if (!LOG.isLoggable(Level.FINE)) return;
        for (ConstraintViolation<?> v : e.getConstraintViolations()) {
            LOG.log(Level.FINE, "Validation failed at {0}: {1}", new Object[]{v.getPropertyPath(), v.getMessage()});
        }
    }

    private static String msgFor(int status) {
        if (status == 404) return Messages.RECORD_NOT_FOUND;
        if (status == 405) return Messages.METHOD_NOT_ALLOWED;
        if (status == 406 || status == 415) return Messages.UNSUPPORTED_MEDIA_TYPE;
        if (status >= 500) return Messages.SERVER_ERROR;
        return Messages.RECORD_NOT_SAVED;
    }

    private static boolean hasJsonCause(Throwable t) {
        Throwable current = t;
        for (int depth = 0; current != null && depth < 10; depth++) {
            if (current.getClass().getName().startsWith("javax.json.")) return true;
            current = current.getCause();
        }
        return false;
    }
}
