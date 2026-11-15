package lt.viko.eif.kmakselis.finalproject.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating a payment.
 */
public record PaymentRequest(
        @NotNull Long orderId,
        @NotBlank String paymentMethod
) {}
