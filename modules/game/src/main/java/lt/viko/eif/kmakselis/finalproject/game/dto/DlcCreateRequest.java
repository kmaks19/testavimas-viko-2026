package lt.viko.eif.kmakselis.finalproject.game.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for creating a new DLC.
 */
public record DlcCreateRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @NotNull LocalDate releaseDate,
        String imageUrl,
        @NotNull Long gameId
) {}
