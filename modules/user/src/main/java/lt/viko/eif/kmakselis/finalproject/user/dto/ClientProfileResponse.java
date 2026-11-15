package lt.viko.eif.kmakselis.finalproject.user.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for client profile data.
 */
public record ClientProfileResponse(
        Long clientId,
        Long userId,
        String firstName,
        String lastName,
        LocalDate birthDate,
        String country,
        String phoneNumber,
        String username,
        String profilePicture,
        LocalDateTime updatedAt
) { }
