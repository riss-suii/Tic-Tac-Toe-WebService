package com.svi.controller;

import com.svi.constant.Messages;
import com.svi.dto.response.HealthResponse;
import com.svi.service.HealthService;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/health")
@Produces(MediaType.APPLICATION_JSON)
public class HealthController {

    @Inject
    private HealthService healthService;

    @GET
    public Response health() {
        if (healthService.isUp()) {
            return Response.ok(new HealthResponse(Messages.STATUS_UP, Messages.SERVICE_RUNNING)).build();
        }
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(new HealthResponse(Messages.STATUS_DOWN, Messages.STORAGE_UNAVAILABLE))
                .build();
    }
}
