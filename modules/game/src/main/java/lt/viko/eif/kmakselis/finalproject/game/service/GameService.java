package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.dto.GameCreateRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameResponse;

import java.util.List;

/**
 * Service interface for game-related operations.
 *
 * @author kmakselis
 */
public interface GameService {

    /**
     * Finds a game by its ID.
     *
     * @param id the game ID
     * @return game response DTO
     */
    GameResponse findByid(Long id);

    /**
     * Returns all games.
     *
     * @return list of game response DTOs
     */
    List<GameResponse> findAll();

    /**
     * Creates a new game.
     *
     * @param request the game data
     * @return the created game
     */
    GameResponse create(GameCreateRequest request);

    /**
     * Updates an existing game.
     *
     * @param id the game ID to update
     * @param request the new game data
     * @return the updated game
     */
    GameResponse update(Long id, GameCreateRequest request);

    /**
     * Deletes a game by ID.
     *
     * @param id the game ID to delete
     */
    void delete(Long id);
}
