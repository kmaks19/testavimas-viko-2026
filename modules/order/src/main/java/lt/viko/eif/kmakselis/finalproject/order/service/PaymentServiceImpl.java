package lt.viko.eif.kmakselis.finalproject.order.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentRequest;
import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentResponse;
import lt.viko.eif.kmakselis.finalproject.order.entity.Order;
import lt.viko.eif.kmakselis.finalproject.order.entity.Payment;
import lt.viko.eif.kmakselis.finalproject.order.entity.PaymentMethod;
import lt.viko.eif.kmakselis.finalproject.order.mapper.OrderMapper;
import lt.viko.eif.kmakselis.finalproject.order.repository.OrderRepository;
import lt.viko.eif.kmakselis.finalproject.order.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of {@link PaymentService}.
 * Creates payments for orders and generates transaction IDs.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Override
    public PaymentResponse findByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order id: " + orderId));
        return orderMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse create(PaymentRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new RuntimeException("Order with id " + request.orderId() + " not found"));
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(PaymentMethod.valueOf(request.paymentMethod()));
        payment.setTransactionId(UUID.randomUUID().toString());
        return orderMapper.toResponse(paymentRepository.save(payment));
    }
}
