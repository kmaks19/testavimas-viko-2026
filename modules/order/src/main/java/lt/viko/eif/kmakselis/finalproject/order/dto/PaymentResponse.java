package lt.viko.eif.kmakselis.finalproject.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for payment data.
 */
public record PaymentResponse(
        Long paymentId,
        Long orderId,
        BigDecimal amount,
        String paymentMethod,
        String paymentStatus,
        LocalDateTime paymentDate,
        String transactionId
) {}
