package lt.viko.eif.kmakselis.finalproject.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for a cart item.
 */
public record CartItemResponse(
        Long cartItemId,
        Long gameId,
        String gameTitle,
        Long dlcId,
        String dlcTitle,
        BigDecimal price,
        LocalDateTime addedAt
) {}
