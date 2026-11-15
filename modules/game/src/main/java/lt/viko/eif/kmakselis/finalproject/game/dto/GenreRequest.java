package lt.viko.eif.kmakselis.finalproject.game.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating or updating a genre.
 */
public record GenreRequest(
        @NotBlank String name
) {}
