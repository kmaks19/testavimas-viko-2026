package lt.viko.eif.kmakselis.finalproject.order.dto;

import java.math.BigDecimal;

/**
 * Response DTO for a single order item.
 */
public record OrderItemResponse(
        Long orderItemId,
        String gameTitle,
        String dlcTitle,
        String keyValue,
        BigDecimal purchasePrice
) {}
