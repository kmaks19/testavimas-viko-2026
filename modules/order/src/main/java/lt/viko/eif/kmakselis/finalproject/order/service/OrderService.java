package lt.viko.eif.kmakselis.finalproject.order.service;

import lt.viko.eif.kmakselis.finalproject.order.dto.OrderResponse;

import java.util.List;

/**
 * Service interface for order-related operations.
 *
 * @author kmakselis
 */
public interface OrderService {

    /**
     * Finds an order by ID.
     *
     * @param id the order ID
     * @return order response DTO
     */
    OrderResponse findById(Long id);

    /**
     * Gets all orders for a client.
     *
     * @param clientId the client ID
     * @return list of orders
     */
    List<OrderResponse> findByClientId(Long clientId);

    /**
     * Creates a new order from the client's current cart items.
     *
     * @param clientId the client placing the order
     * @return the created order
     */
    OrderResponse createFromCart(Long clientId);

    /**
     * Updates the status of an order.
     *
     * @param id the order ID
     * @param status the new status string
     */
    void updateStatus(Long id, String status);
}
