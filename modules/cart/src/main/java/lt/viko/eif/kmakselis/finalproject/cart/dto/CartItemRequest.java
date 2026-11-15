package lt.viko.eif.kmakselis.finalproject.cart.dto;

/**
 * Request DTO for adding an item to the cart.
 * Either gameId or dlcId should be provided.
 */
public record CartItemRequest(
        Long gameId,
        Long dlcId
) {}
