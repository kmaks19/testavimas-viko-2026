package lt.viko.eif.kmakselis.finalproject.game.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for game discount data.
 */
public record GameDiscountResponse(
        Long discountId,
        Long gameId,
        BigDecimal salePrice,
        LocalDateTime startDate,
        LocalDateTime endDate,
        String description
) {}
