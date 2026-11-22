
package lt.viko.eif.kmakselis.finalproject.order.service;

import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentResponse;
import lt.viko.eif.kmakselis.finalproject.order.entity.Order;
import lt.viko.eif.kmakselis.finalproject.order.entity.Payment;
import lt.viko.eif.kmakselis.finalproject.order.entity.PaymentMethod;
import lt.viko.eif.kmakselis.finalproject.order.repository.PaymentRepository;
import lt.viko.eif.kmakselis.finalproject.order.repository.OrderRepository;
import lt.viko.eif.kmakselis.finalproject.order.mapper.OrderMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentRequest;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private PaymentServiceImpl paymentService;


    /* Negative Test */
    @Test
    void findByOrderId_shouldThrowWhenPaymentNotFound() {

        Long orderId = 999L;

        when(paymentRepository.findByOrder_OrderId(orderId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.findByOrderId(orderId)
        );

        assertEquals(
                "Payment not found for order id: 999",
                exception.getMessage()
        );

        verify(paymentRepository).findByOrder_OrderId(orderId);
        verifyNoInteractions(orderRepository, orderMapper);
    }


    /* Negative Test */
    @Test
    void create_shouldThrowWhenOrderNotFound() {

        Long orderId = 999L;

        PaymentRequest request = mock(PaymentRequest.class);

        when(request.orderId()).thenReturn(orderId);

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.create(request)
        );

        assertEquals(
                "Order with id 999 not found",
                exception.getMessage()
        );

        verify(orderRepository).findById(orderId);
        verify(paymentRepository, never()).save(any());
        verifyNoInteractions(paymentRepository, orderMapper);
    }

    /* Happy Path */
    @Test
    void create_shouldCreatePaymentSuccessfully() {

        Long orderId = 1L;

        PaymentRequest request = mock(PaymentRequest.class);
        Order order = new Order();
        order.setTotalAmount(new BigDecimal("29.99"));

        PaymentResponse expectedResponse = mock(PaymentResponse.class);

        when(request.orderId()).thenReturn(orderId);
        when(request.paymentMethod())
                .thenReturn(PaymentMethod.values()[0].name());

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.of(order));

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderMapper.toResponse(any(Payment.class)))
                .thenReturn(expectedResponse);

        PaymentResponse result = paymentService.create(request);

        assertSame(expectedResponse, result);

        ArgumentCaptor<Payment> captor =
                ArgumentCaptor.forClass(Payment.class);

        verify(paymentRepository).save(captor.capture());

        Payment savedPayment = captor.getValue();

        assertSame(order, savedPayment.getOrder());
        assertEquals(new BigDecimal("29.99"), savedPayment.getAmount());
        assertEquals(PaymentMethod.values()[0], savedPayment.getPaymentMethod());
        assertNotNull(savedPayment.getTransactionId());

        verify(orderRepository).findById(orderId);
        verify(orderMapper).toResponse(savedPayment);
    }

    /* Positive. Ieskoma pagal 1 id */
    @Test
    void findByOrderId_shouldReturnPayment() {
        Long orderId = 1L;

        Payment payment = new Payment();
        PaymentResponse response = mock(PaymentResponse.class);

        when(paymentRepository.findByOrder_OrderId(orderId))
                .thenReturn(Optional.of(payment));
        when(orderMapper.toResponse(payment))
                .thenReturn(response);

        PaymentResponse result =
                paymentService.findByOrderId(orderId);

        assertSame(response, result);
        verify(paymentRepository)
                .findByOrder_OrderId(orderId);
        verify(orderMapper).toResponse(payment);
    }



}
