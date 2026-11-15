package lt.viko.eif.kmakselis.finalproject.user.dto;

import java.time.LocalDateTime;

/**
 * Response DTO for user account data.
 */
public record UserResponse(
        Long id,
        String email,
        String role,
        boolean active,
        boolean emailVerified,
        LocalDateTime lastLogin,
        LocalDateTime createdAt
) {}
