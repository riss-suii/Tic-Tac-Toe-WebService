package com.svi.controller;

import com.svi.constant.Messages;
import com.svi.dto.response.GameIdDto;
import com.svi.dto.response.GameListResponse;
import com.svi.dto.response.MoveListResponse;
import com.svi.dto.response.PlayerListResponse;
import com.svi.mapper.MoveMapper;
import com.svi.service.PlayerService;
import com.svi.utils.Patterns;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.validation.constraints.Pattern;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.List;

@RequestScoped
@Path("/players")
public class PlayerController {

    private final PlayerService playerService;

    @Inject
    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    protected PlayerController() {
        this.playerService = null;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public PlayerListResponse listPlayers() {
        return new PlayerListResponse(MoveMapper.toPlayerIdDtos(playerService.listPlayerIds()), Messages.FOUND);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/{playerid}/games")
    public GameListResponse getGames(
            @PathParam("playerid")
            @Pattern(regexp = Patterns.UUID, message = Messages.PATH_PLAYER_ID_INVALID) String playerId) {
        List<GameIdDto> games = MoveMapper.toGameIdDtos(playerService.getGameIds(playerId));
        return new GameListResponse(games, Messages.FOUND);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/{playerid}/moves")
    public MoveListResponse getMoves(
            @PathParam("playerid")
            @Pattern(regexp = Patterns.UUID, message = Messages.PATH_PLAYER_ID_INVALID) String playerId) {
        return new MoveListResponse(MoveMapper.toMoveDtos(playerService.getMoves(playerId)), Messages.FOUND);
    }
}
