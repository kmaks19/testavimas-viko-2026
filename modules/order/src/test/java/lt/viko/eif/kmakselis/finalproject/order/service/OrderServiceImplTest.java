
package lt.viko.eif.kmakselis.finalproject.order.service;

import lt.viko.eif.kmakselis.finalproject.order.entity.Order;
import lt.viko.eif.kmakselis.finalproject.order.entity.OrderStatus;
import lt.viko.eif.kmakselis.finalproject.order.repository.OrderRepository;
import lt.viko.eif.kmakselis.finalproject.order.repository.OrderItemRepository;
import lt.viko.eif.kmakselis.finalproject.order.mapper.OrderMapper;
import lt.viko.eif.kmakselis.finalproject.order.dto.OrderResponse;

import lt.viko.eif.kmakselis.finalproject.cart.repository.CartItemRepository;
import lt.viko.eif.kmakselis.finalproject.user.repository.ClientProfileRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.GameKeyRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.DlcKeyRepository;

import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ClientProfileRepository clientProfileRepository;

    @Mock
    private GameKeyRepository gameKeyRepository;

    @Mock
    private DlcKeyRepository dlcKeyRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    /* Negative Test */
    @Test
    void findById_shouldThrowWhenOrderNotFound() {

        Long orderId = 999L;

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.findById(orderId)
        );

        assertEquals(
                "Order with id 999 not found",
                exception.getMessage()
        );

        verify(orderRepository).findById(orderId);
        verifyNoInteractions(orderItemRepository, orderMapper);
    }


    /* Edge Test. Klientas 1 neturi uzsakymu */
    @Test
    void findByClientId_shouldReturnEmptyList() {

        Long clientId = 1L;

        when(orderRepository.findByClient_ClientId(clientId))
                .thenReturn(List.of());

        List<OrderResponse> result =
                orderService.findByClientId(clientId);

        assertTrue(result.isEmpty());

        verify(orderRepository, times(1))
                .findByClient_ClientId(clientId);

        verifyNoInteractions(orderItemRepository, orderMapper);
    }


    /* Negative Test */
    @Test
    void createFromCart_shouldThrowWhenClientNotFound() {

        Long clientId = 999L;

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.createFromCart(clientId)
        );

        assertEquals(
                "Client with id 999 not found",
                exception.getMessage()
        );

        verify(clientProfileRepository, times(1))
                .findById(clientId);

        verifyNoInteractions(
                cartItemRepository,
                orderRepository,
                orderItemRepository,
                gameKeyRepository,
                dlcKeyRepository,
                orderMapper
        );
    }


    /* Negative. Krepselis tuscias, vartotojas egzistuoja */
    @Test
    void createFromCart_shouldThrowWhenCartEmpty() {

        Long clientId = 1L;

        ClientProfile client = new ClientProfile();

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));

        when(cartItemRepository.findByClient_ClientId(clientId))
                .thenReturn(List.of());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.createFromCart(clientId)
        );

        assertEquals(
                "Cart is empty",
                exception.getMessage()
        );

        verify(clientProfileRepository).findById(clientId);

        verify(cartItemRepository)
                .findByClient_ClientId(clientId);

        verifyNoInteractions(
                orderRepository,
                orderItemRepository,
                gameKeyRepository,
                dlcKeyRepository,
                orderMapper
        );
    }

    /* Happy Path testas */
    @Test
    void updateStatus_shouldUpdateOrderStatus() {

        Long orderId = 1L;
        Order order = new Order();

        order.setStatus(OrderStatus.pending);

        OrderStatus newStatus = OrderStatus.paid;

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.of(order));

        orderService.updateStatus(orderId, newStatus.name());

        assertEquals(OrderStatus.paid, order.getStatus());

        verify(orderRepository).findById(orderId);
        verify(orderRepository).save(order);
    }


    /* Negative Test */
    @Test
    void updateStatus_shouldThrowWhenOrderNotFound() {

        Long orderId = 999L;
        String status = OrderStatus.values()[0].name();

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.updateStatus(orderId, status)
        );

        assertEquals(
                "Order with id 999 not found",
                exception.getMessage()
        );

        verify(orderRepository).findById(orderId);
        verify(orderRepository, never()).save(any(Order.class));
    }


    /* Happy Path */
    @Test
    void findById_shouldReturnOrder() {

        Long orderId = 1L;

        Order order = new Order();

        OrderResponse mappedResponse = mock(OrderResponse.class);

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.of(order));

        when(orderItemRepository.findByOrder_OrderId(orderId))
                .thenReturn(List.of());

        when(orderMapper.toResponse(order))
                .thenReturn(mappedResponse);

        when(orderMapper.toItemResponseList(List.of()))
                .thenReturn(List.of());

        OrderResponse result = orderService.findById(orderId);

        assertNotNull(result);

        verify(orderRepository).findById(orderId);

        verify(orderItemRepository)
                .findByOrder_OrderId(orderId);

        verify(orderMapper).toResponse(order);
        verify(orderMapper).toItemResponseList(List.of());
    }










}
