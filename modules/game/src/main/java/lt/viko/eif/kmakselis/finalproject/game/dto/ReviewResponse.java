package lt.viko.eif.kmakselis.finalproject.game.dto;

import java.time.LocalDateTime;

/**
 * Response DTO for review data.
 */
public record ReviewResponse(
        Long reviewId,
        Long clientId,
        String username,
        Long gameId,
        String gameTitle,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {}
