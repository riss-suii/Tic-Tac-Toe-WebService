package com.svi.controller;

import com.svi.constant.Messages;
import com.svi.dto.response.HealthResponse;
import com.svi.service.HealthService;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@RequestScoped
@Path("/health")
public class HealthController {

    private final HealthService healthService;

    @Inject
    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    /** Required by CDI to create the client proxy. */
    protected HealthController() {
        this.healthService = null;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response health() {
        if (healthService.isUp()) {
            return Response.ok(new HealthResponse(Messages.STATUS_UP, Messages.SERVICE_RUNNING)).build();
        }
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(new HealthResponse(Messages.STATUS_DOWN, Messages.STORAGE_UNAVAILABLE))
                .build();
    }
}
