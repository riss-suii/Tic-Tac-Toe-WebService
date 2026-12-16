package com.svi.controller;

import com.svi.constant.Messages;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.GameListResponse;
import com.svi.dto.response.GameResultResponse;
import com.svi.dto.response.MessageResponse;
import com.svi.dto.response.MoveListResponse;
import com.svi.mapper.MoveMapper;
import com.svi.service.GameService;
import com.svi.utils.Patterns;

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
import java.util.Locale;

@Path("/games")
@Produces(MediaType.APPLICATION_JSON)
public class GameController {

    @Inject
    private GameService gameService;

    @POST
    @Path("/moves")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response saveMove(@NotNull(message = Messages.BODY_REQUIRED) @Valid SaveMoveRequest request) {
        gameService.saveMove(request);
        return Response.status(Response.Status.CREATED)
                .entity(new MessageResponse(Messages.SAVED))
                .build();
    }

    @GET
    public GameListResponse listGames() {
        return new GameListResponse(MoveMapper.toGameIdDtos(gameService.listGameIds()), Messages.FOUND);
    }

    @GET
    @Path("/{gameId}/moves")
    public MoveListResponse getMoves(
            @PathParam("gameId")
            @Pattern(regexp = Patterns.UUID, message = Messages.PATH_GAME_ID_INVALID) String gameId) {
        return new MoveListResponse(MoveMapper.toMoveDtos(gameService.getMoves(gameId)), Messages.FOUND);
    }

    @GET
    @Path("/{gameId}/result")
    public GameResultResponse getResult(
            @PathParam("gameId")
            @Pattern(regexp = Patterns.UUID, message = Messages.PATH_GAME_ID_INVALID) String gameId) {
        return new GameResultResponse(gameId.toLowerCase(Locale.ROOT), gameService.getResult(gameId), Messages.FOUND);
    }
}
