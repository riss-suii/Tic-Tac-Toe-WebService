package com.svi.exception;

import com.svi.constant.ErrorResponses;
import com.svi.constant.Messages;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class UnexpectedExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOG = Logger.getLogger(UnexpectedExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable t) {
        if (t instanceof VirtualMachineError) throw (VirtualMachineError) t;
        LOG.log(Level.SEVERE, "Unexpected exception", t);
        return ErrorResponses.of(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), Messages.SERVER_ERROR);
    }
}
