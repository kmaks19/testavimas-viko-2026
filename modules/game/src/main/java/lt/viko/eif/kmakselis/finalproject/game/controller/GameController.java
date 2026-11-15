package lt.viko.eif.kmakselis.finalproject.game.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameCreateRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameResponse;
import lt.viko.eif.kmakselis.finalproject.game.service.GameService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for managing games.
 * Handles CRUD operations on the /api/games endpoint.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    /**
     * Gets a game by its ID.
     *
     * @param id the game ID
     * @return the game wrapped in an EntityModel with HATEOAS links
     */
    @GetMapping("/{id}")
    public EntityModel<GameResponse> getById(@PathVariable("id") Long id) {
        GameResponse game = gameService.findByid(id);
        return EntityModel.of(
                game,
                linkTo(methodOn(GameController.class).getById(id)).withSelfRel()
        );
    }

    /**
     * Returns all games.
     *
     * @return collection of games with HATEOAS links
     */
    @GetMapping
    public CollectionModel<EntityModel<GameResponse>> getAll() {
        List<EntityModel<GameResponse>> games = gameService.findAll().stream()
                .map(game -> EntityModel.of(
                        game,
                        linkTo(methodOn(GameController.class).getById(game.gameId())).withSelfRel(),
                        linkTo(methodOn(GameController.class).getAll()).withRel("games")
                )).toList();
        return CollectionModel.of(
                games,
                linkTo(methodOn(GameController.class).getAll()).withSelfRel()
        );
    }

    /**
     * Creates a new game.
     *
     * @param request the game data to create
     * @return the created game with 201 status
     */
    @PostMapping
    public ResponseEntity<EntityModel<GameResponse>> create(@Valid @RequestBody GameCreateRequest request) {
        GameResponse created = gameService.create(request);

        EntityModel<GameResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(GameController.class).getById(created.gameId())).withSelfRel(),
                linkTo(methodOn(GameController.class).getAll()).withRel("games")
        );
        return ResponseEntity
                .created(linkTo(methodOn(GameController.class).getById(created.gameId())).toUri())
                .body(model);
    }

    /**
     * Updates an existing game.
     *
     * @param id the ID of the game to update
     * @param request the updated game data
     * @return the updated game
     */
    @PutMapping("/{id}")
    public EntityModel<GameResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody GameCreateRequest request
    ) {
        GameResponse updated = gameService.update(id, request);

        return EntityModel.of(
                updated,
                linkTo(methodOn(GameController.class).getById(updated.gameId())).withSelfRel(),
                linkTo(methodOn(GameController.class).getAll()).withRel("games")
        );
    }

    /**
     * Deletes a game by ID.
     *
     * @param id the ID of the game to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        gameService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
