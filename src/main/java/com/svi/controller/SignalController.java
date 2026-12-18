package com.svi.controller;

import com.svi.constant.Limits;
import com.svi.constant.Messages;
import com.svi.dto.request.SignalRequest;
import com.svi.dto.response.SignalResponse;
import com.svi.service.SignalService;
import com.svi.utils.Patterns;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@RequestScoped
@Path("/signals")
public class SignalController {
    private final SignalService signalService;

    @Inject
    public SignalController(SignalService signalService) {
        this.signalService = signalService;
    }

    protected SignalController() {
        this.signalService = null;
    }

    @POST
    @Path("/rematch/{key}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public SignalResponse rematch(
            @PathParam("key")
            @Pattern(regexp = Patterns.GAME_KEY, message = Messages.GAME_KEY_INVALID) String key,
            @NotNull(message = Messages.BODY_REQUIRED) @Valid SignalRequest request) {
        return signalService.rematch(key, request);
    }

    @POST
    @Path("/leave/{key}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public SignalResponse leave(
            @PathParam("key")
            @Pattern(regexp = Patterns.GAME_KEY, message = Messages.GAME_KEY_INVALID) String key,
            @NotNull(message = Messages.BODY_REQUIRED) @Valid SignalRequest request) {
        return signalService.leave(key, request);
    }

    @GET
    @Path("/{key}")
    @Produces(MediaType.APPLICATION_JSON)
    public SignalResponse signals(
            @PathParam("key")
            @Pattern(regexp = Patterns.GAME_KEY, message = Messages.GAME_KEY_INVALID) String key,
            @QueryParam("round")
            @NotNull(message = Messages.ROUND_REQUIRED)
            @Min(value = Limits.MIN_ROUND, message = Messages.ROUND_INVALID)
            @Max(value = Limits.MAX_ROUND, message = Messages.ROUND_INVALID) Integer round) {
        return signalService.signals(key, round);
    }
}
