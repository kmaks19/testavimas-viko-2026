package lt.viko.eif.kmakselis.finalproject.game.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for game data.
 */
public record GameResponse(
        Long gameId,
        String title,
        String description,
        BigDecimal price,
        LocalDate releaseDate,
        String ageRating,
        String imageUrl,
        String publisherName,
        LocalDateTime createdAt
) {}
