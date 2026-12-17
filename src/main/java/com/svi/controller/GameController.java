package com.svi.controller;

import com.svi.constant.Messages;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.MessageResponse;
import com.svi.dto.response.MoveListResponse;
import com.svi.mapper.MoveMapper;
import com.svi.service.GameService;
import com.svi.utils.Patterns;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@RequestScoped
@Path("/games")
public class GameController {
    private final GameService gameService;

    @Inject
    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    protected GameController() {
        this.gameService = null;
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/save")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response saveMove(@NotNull(message = Messages.BODY_REQUIRED) @Valid SaveMoveRequest request) {
        gameService.saveMove(request);
        return Response.ok(new MessageResponse(Messages.SAVED))
                .build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/{gameid}")
    public MoveListResponse getMoves(
            @PathParam("gameid")
            @Pattern(regexp = Patterns.UUID, message = Messages.PATH_GAME_ID_INVALID) String gameId) {
        return new MoveListResponse(MoveMapper.toMoveDtos(gameService.getMoves(gameId)), Messages.FOUND);
    }
}
