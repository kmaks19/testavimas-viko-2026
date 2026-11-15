package lt.viko.eif.kmakselis.finalproject.game.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request DTO for creating a game discount.
 */
public record GameDiscountRequest(
        @NotNull Long gameId,
        @NotNull @DecimalMin("0.0") BigDecimal salePrice,
        @NotNull LocalDateTime startDate,
        @NotNull LocalDateTime endDate,
        String description
) {}

