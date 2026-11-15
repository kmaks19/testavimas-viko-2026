package lt.viko.eif.kmakselis.finalproject.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request DTO for creating or updating a client profile.
 */
public record ClientProfileRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull LocalDate birthDate,
        @NotBlank String country,
        @NotBlank String address,
        String phoneNumber,
        String username,
        String profilePicture
) {}
