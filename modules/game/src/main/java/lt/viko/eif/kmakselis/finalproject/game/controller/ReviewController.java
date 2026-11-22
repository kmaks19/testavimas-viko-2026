package lt.viko.eif.kmakselis.finalproject.game.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewResponse;
import lt.viko.eif.kmakselis.finalproject.game.service.ReviewService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for game reviews.
 * Handles creating, reading, updating and deleting reviews at /api/reviews.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * Gets a review by its ID.
     *
     * @param id the review ID
     * @return the review with HATEOAS links
     */
    @GetMapping("/{id}")
    public EntityModel<ReviewResponse> getById(@PathVariable("id") Long id) {
        ReviewResponse review = reviewService.findById(id);

        return EntityModel.of(
                review,
                linkTo(methodOn(ReviewController.class).getById(id)).withSelfRel()
        );
    }

    /**
     * Gets all reviews for a specific game.
     *
     * @param gameId the game ID to get reviews for
     * @return collection of reviews for that game
     */
    @GetMapping("/game/{id}")
    public CollectionModel<EntityModel<ReviewResponse>> getByGameId(@PathVariable("id") Long gameId) {
        List<EntityModel<ReviewResponse>> reviews = reviewService.findByGameId(gameId).stream()
                .map(review -> EntityModel.of(
                        review,
                        linkTo(methodOn(ReviewController.class).getById(review.reviewId())).withSelfRel(),
                        linkTo(methodOn(GameController.class).getById(gameId)).withRel("game")
                )).toList();
        return CollectionModel.of(
                reviews,
                linkTo(methodOn(ReviewController.class).getByGameId(gameId)).withSelfRel()
        );
    }

    /**
     * Creates a new review for a game.
     *
     * @param clientId the client who writes the review
     * @param request the review data (game ID, rating, comment)
     * @return the created review with 201 status
     */
    @PostMapping
    public ResponseEntity<EntityModel<ReviewResponse>> create(
            @RequestParam("clientId") Long clientId,
            @Valid @RequestBody ReviewRequest request
    ) {
        ReviewResponse created = reviewService.create(clientId, request);

        EntityModel<ReviewResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(ReviewController.class).getById(created.reviewId())).withSelfRel(),
                linkTo(methodOn(ReviewController.class).getByGameId(created.gameId())).withRel("game")
        );

        return ResponseEntity
                .created(linkTo(methodOn(ReviewController.class).getById(created.reviewId())).toUri())
                .body(model);
    }

    /**
     * Updates an existing review.
     *
     * @param id the review ID
     * @param request the updated review data
     * @return the updated review
     */
    @PutMapping("/{id}")
    public EntityModel<ReviewResponse> update(@PathVariable("id") Long id, @Valid @RequestBody ReviewRequest request) {
        ReviewResponse updated = reviewService.update(id, request);

        return EntityModel.of(
                updated,
                linkTo(methodOn(ReviewController.class).getById(updated.reviewId())).withSelfRel(),
                linkTo(methodOn(ReviewController.class).getByGameId(updated.gameId())).withRel("game")
        );
    }

    /**
     * Deletes a review by ID.
     *
     * @param id the review ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        reviewService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
