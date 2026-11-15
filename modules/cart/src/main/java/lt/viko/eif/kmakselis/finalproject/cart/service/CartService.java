package lt.viko.eif.kmakselis.finalproject.cart.service;

import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemRequest;
import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemResponse;

import java.util.List;

/**
 * Service interface for shopping cart operations.
 *
 * @author kmakselis
 */
public interface CartService {

    /**
     * Gets all cart items for a client.
     *
     * @param clientId the client ID
     * @return list of cart items
     */
    List<CartItemResponse> findByClientId(Long clientId);

    /**
     * Adds a game or DLC to the cart.
     *
     * @param clientId the client adding the item
     * @param request contains gameId or dlcId
     * @return the added cart item
     */
    CartItemResponse addItem(Long clientId, CartItemRequest request);

    /**
     * Removes a single item from the cart.
     *
     * @param cartItemId the cart item ID to remove
     */
    void removeItem(Long cartItemId);

    /**
     * Removes all items from a client's cart.
     *
     * @param clientId the client whose cart to clear
     */
    void clearCart(Long clientId);
}
