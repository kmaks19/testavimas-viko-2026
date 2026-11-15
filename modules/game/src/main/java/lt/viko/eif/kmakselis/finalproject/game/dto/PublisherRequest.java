package lt.viko.eif.kmakselis.finalproject.game.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating or updating a publisher.
 */
public record PublisherRequest(
        @NotBlank String name,
        @NotBlank String country,
        String email,
        String phoneNumber,
        String website
) {}
