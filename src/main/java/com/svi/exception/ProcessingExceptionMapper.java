package com.svi.exception;

import com.svi.constant.ErrorResponses;
import com.svi.constant.Messages;

import javax.json.JsonException;
import javax.json.bind.JsonbException;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class ProcessingExceptionMapper implements ExceptionMapper<ProcessingException> {
    private static final Logger LOG = Logger.getLogger(ProcessingExceptionMapper.class.getName());
    private static final int MAX_CAUSE_DEPTH = 10;

    @Override
    public Response toResponse(ProcessingException e) {
        if (hasJsonCause(e)) {
            return ErrorResponses.of(Response.Status.BAD_REQUEST.getStatusCode(), Messages.BAD_REQUEST);
        }
        LOG.log(Level.SEVERE, "Unexpected exception", e);
        return ErrorResponses.of(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), Messages.SERVER_ERROR);
    }

    private static boolean hasJsonCause(Throwable t) {
        Throwable current = t;
        for (int depth = 0; current != null && depth < MAX_CAUSE_DEPTH; depth++) {
            if (current instanceof JsonbException || current instanceof JsonException) return true;
            current = current.getCause();
        }
        return false;
    }
}
