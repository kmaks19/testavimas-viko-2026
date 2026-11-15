package lt.viko.eif.kmakselis.finalproject.game.dto;

import java.time.LocalDateTime;

/**
 * Response DTO for a game activation key.
 */
public record GameKeyResponse(
        Long gameKeyId,
        String keyValue,
        Long gameId,
        String gameTitle,
        String status,
        LocalDateTime soldAt,
        LocalDateTime usedAt
) {}
