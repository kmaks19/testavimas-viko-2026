package lt.viko.eif.kmakselis.finalproject.order.service;

import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentRequest;
import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentResponse;

/**
 * Service interface for payment processing.
 *
 * @author kmakselis
 */
public interface PaymentService {

    /**
     * Finds a payment by order ID.
     *
     * @param orderId the order ID
     * @return the payment for that order
     */
    PaymentResponse findByOrderId(Long orderId);

    /**
     * Creates a new payment for an order.
     *
     * @param request contains order ID and payment method
     * @return the created payment
     */
    PaymentResponse create(PaymentRequest request);
}
