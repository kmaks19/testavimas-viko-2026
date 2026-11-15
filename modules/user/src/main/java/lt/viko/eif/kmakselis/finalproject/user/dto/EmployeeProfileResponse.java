package lt.viko.eif.kmakselis.finalproject.user.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for employee profile data.
 */
public record EmployeeProfileResponse(
        Long employeeId,
        Long userId,
        Long firstName,
        Long lastName,
        LocalDate birthDate,
        LocalDate hireDate,
        String phoneNumber,
        String profilePicture,
        LocalDateTime updatedAt
) {}
