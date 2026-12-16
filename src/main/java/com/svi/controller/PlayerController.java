package com.svi.controller;

import com.svi.constant.Messages;
import com.svi.dto.response.GameIdDto;
import com.svi.dto.response.GameListResponse;
import com.svi.dto.response.MoveListResponse;
import com.svi.dto.response.PlayerListResponse;
import com.svi.mapper.MoveMapper;
import com.svi.service.PlayerService;
import com.svi.utils.Patterns;

import javax.inject.Inject;
import javax.validation.constraints.Pattern;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/players")
@Produces(MediaType.APPLICATION_JSON)
public class PlayerController {

    @Inject
    private PlayerService playerService;

    @GET
    public PlayerListResponse listPlayers() {
        return new PlayerListResponse(MoveMapper.toPlayerIdDtos(playerService.listPlayerIds()), Messages.FOUND);
    }

    @GET
    @Path("/{playerId}/games")
    public GameListResponse getGames(
            @PathParam("playerId")
            @Pattern(regexp = Patterns.UUID, message = Messages.PATH_PLAYER_ID_INVALID) String playerId) {
        List<GameIdDto> games = MoveMapper.toGameIdDtos(playerService.getGameIds(playerId));
        return new GameListResponse(games, Messages.FOUND);
    }

    @GET
    @Path("/{playerId}/moves")
    public MoveListResponse getMoves(
            @PathParam("playerId")
            @Pattern(regexp = Patterns.UUID, message = Messages.PATH_PLAYER_ID_INVALID) String playerId) {
        return new MoveListResponse(MoveMapper.toMoveDtos(playerService.getMoves(playerId)), Messages.FOUND);
    }
}
