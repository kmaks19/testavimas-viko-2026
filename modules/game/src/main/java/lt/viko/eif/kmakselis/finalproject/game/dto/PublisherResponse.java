package lt.viko.eif.kmakselis.finalproject.game.dto;

/**
 * Response DTO for publisher data.
 */
public record PublisherResponse(
        Long publisherId,
        String name,
        String country,
        String email,
        String phoneNumber,
        String website
) {}
