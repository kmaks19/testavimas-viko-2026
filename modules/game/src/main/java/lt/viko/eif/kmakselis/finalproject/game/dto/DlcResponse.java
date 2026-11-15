package lt.viko.eif.kmakselis.finalproject.game.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for DLC data.
 */
public record DlcResponse(
        Long dlcId,
        String title,
        String description,
        BigDecimal price,
        LocalDate releaseDate,
        String imageUrl,
        Long gameId,
        String gameTitle
) {}
