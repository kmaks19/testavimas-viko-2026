package lt.viko.eif.kmakselis.finalproject.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for order data, including its items.
 */
public record OrderResponse(
        Long orderId,
        Long clientId,
        LocalDateTime orderDate,
        BigDecimal totalAmount,
        String status,
        List<OrderItemResponse> items
) {}
