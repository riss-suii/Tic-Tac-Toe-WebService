package com.svi.controller;

import com.svi.constant.Messages;
import com.svi.dto.request.DiceRollRequest;
import com.svi.dto.response.DiceRollResponse;
import com.svi.service.DiceRollService;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@RequestScoped
@Path("/dice")
public class DiceRollController {
    private final DiceRollService diceRollService;

    @Inject
    public DiceRollController(DiceRollService diceRollService) {
        this.diceRollService = diceRollService;
    }

    protected DiceRollController() {
        this.diceRollService = null;
    }

    @POST
    @Path("/roll")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public DiceRollResponse roll(@NotNull(message = Messages.BODY_REQUIRED) @Valid DiceRollRequest request) {
        return diceRollService.roll(request);
    }
}
