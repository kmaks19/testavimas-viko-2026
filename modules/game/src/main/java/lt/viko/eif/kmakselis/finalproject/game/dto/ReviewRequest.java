package lt.viko.eif.kmakselis.finalproject.game.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating or updating a review.
 */
public record ReviewRequest(
        @NotNull Long gameId,
        @NotNull @Min(1) @Max(5) Integer rating,
        @NotBlank String comment
) {}
