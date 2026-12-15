package com.svi.exceptions;

import com.svi.constant.ErrorMessages;
import com.svi.dto.response.MessageResponse;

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
            LOG.log(Level.FINE, "{0}: {1}", new Object[]{e.getClass().getSimpleName(), e.getMessage()});
            return new Outcome(e.getStatus(), msgFor(e.getStatus()));
        }
        if (t instanceof WebApplicationException) {
            int status = ((WebApplicationException) t).getResponse().getStatus();
            if (status >= 400 && status < 500) return new Outcome(status, msgFor(status));
        }
        if (hasJsonCause(t)) {
            return new Outcome(400, ErrorMessages.BAD_REQUEST);
        }
        LOG.log(Level.SEVERE, "Unexpected exception", t);
        return new Outcome(500, ErrorMessages.SERVER_ERROR);
    }

    private static String msgFor(int status) {
        if (status == 400) return ErrorMessages.BAD_REQUEST;
        if (status == 404) return ErrorMessages.NOT_FOUND;
        if (status == 405) return "Method not allowed.";
        if (status == 406 || status == 415) return "Unsupported media type.";
        if (status >= 500) return ErrorMessages.SERVER_ERROR;
        return ErrorMessages.BAD_REQUEST;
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
