package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewResponse;

import java.util.List;

/**
 * Service interface for review operations.
 *
 * @author kmakselis
 */
public interface ReviewService {

    /**
     * Finds a review by its ID.
     *
     * @param id the review ID
     * @return the review
     */
    ReviewResponse findById(Long id);

    /**
     * Gets all reviews for a specific game.
     *
     * @param gameId the game ID
     * @return list of reviews for that game
     */
    List<ReviewResponse> findByGameId(Long gameId);

    /**
     * Creates a new review.
     *
     * @param clientId the client writing the review
     * @param request the review data
     * @return the created review
     */
    ReviewResponse create(Long clientId, ReviewRequest request);

    /**
     * Updates a review.
     *
     * @param id the review ID
     * @param request the updated review data
     * @return the updated review
     */
    ReviewResponse update(Long id, ReviewRequest request);

    /**
     * Deletes a review by ID.
     *
     * @param id the review ID
     */
    void delete(Long id);
}
