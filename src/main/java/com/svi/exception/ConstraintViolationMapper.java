package com.svi.exception;

import com.svi.dto.response.MessageResponse;

import javax.validation.ConstraintViolationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Bean Validation failures would otherwise be answered by the container's built-in
 * ValidationException mapper, which is more specific than the Throwable mapper in
 * GlobalExceptionHandler. This mapper keeps the response body in the API's {"msg": ...} format.
 */
@Provider
public class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException e) {
        GlobalExceptionHandler.Outcome outcome = GlobalExceptionHandler.resolve(e);
        return Response.status(outcome.getStatus())
                .entity(new MessageResponse(outcome.getMsg()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
