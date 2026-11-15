package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.dto.GenreRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GenreResponse;

import java.util.List;

/**
 * Service interface for genre operations.
 *
 * @author kmakselis
 */
public interface GenreService {

    /**
     * Finds a genre by ID.
     *
     * @param id the genre ID
     * @return genre response DTO
     */
    GenreResponse findById(Long id);

    /**
     * Returns all genres.
     *
     * @return list of all genres
     */
    List<GenreResponse> findAll();

    /**
     * Creates a new genre.
     *
     * @param request the genre data
     * @return the created genre
     */
    GenreResponse create(GenreRequest request);

    /**
     * Updates an existing genre.
     *
     * @param id the genre ID
     * @param request the updated data
     * @return the updated genre
     */
    GenreResponse update(Long id, GenreRequest request);

    /**
     * Deletes a genre by ID.
     *
     * @param id the genre ID
     */
    void delete(Long id);
}
