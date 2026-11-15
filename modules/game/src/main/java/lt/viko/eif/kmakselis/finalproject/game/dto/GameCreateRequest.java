package lt.viko.eif.kmakselis.finalproject.game.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for creating or updating a game.
 */
public record GameCreateRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @NotNull LocalDate releaseDate,
        @NotBlank String ageRating,
        String imageUrl,
        @NotNull Long publisherId
) {}
