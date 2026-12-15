
package lt.viko.eif.kmakselis.finalproject.order.service;

import lt.viko.eif.kmakselis.finalproject.cart.entity.CartItem;
import lt.viko.eif.kmakselis.finalproject.game.entity.*;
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

import java.math.BigDecimal;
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

    /* Negative. Nera laisvu aktyvacijos raktu */
    @Test
    void createFromCart_shouldThrowWhenGameKeysUnavailable() {
        Long clientId = 1L;

        ClientProfile client = new ClientProfile();
        Game game = new Game();
        game.setGameId(10L);
        game.setTitle("Minecraft");

        CartItem item = new CartItem();
        item.setGame(game);

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));
        when(cartItemRepository.findByClient_ClientId(clientId))
                .thenReturn(List.of(item));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(gameKeyRepository.findByGame_GameIdAndStatus(
                10L, KeyStatus.available))
                .thenReturn(List.of());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> orderService.createFromCart(clientId)
        );

        assertEquals(
                "No available keys for game: Minecraft",
                ex.getMessage()
        );
    }

    /* Negative. Nera laisvu dlc aktyvacijos raktu */
    @Test
    void createFromCart_shouldThrowWhenDlcKeysUnavailable() {
        Long clientId = 1L;

        ClientProfile client = new ClientProfile();
        Dlc dlc = new Dlc();
        dlc.setDlcId(20L);
        dlc.setTitle("Expansion");

        CartItem item = new CartItem();
        item.setDlc(dlc);

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));
        when(cartItemRepository.findByClient_ClientId(clientId))
                .thenReturn(List.of(item));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(dlcKeyRepository.findByDlc_DlcIdAndStatus(
                20L, KeyStatus.available))
                .thenReturn(List.of());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> orderService.createFromCart(clientId)
        );

        assertEquals(
                "No available keys for dlc: Expansion",
                ex.getMessage()
        );
    }

    /* Positive. Sukuriamas uzsakymas su zaidimu */
    @Test
    void createFromCart_shouldCreateOrderWithGame() {
        Long clientId = 1L;

        ClientProfile client = new ClientProfile();
        Game game = new Game();
        game.setGameId(10L);
        game.setPrice(new BigDecimal("29.99"));

        GameKey key = new GameKey();
        CartItem item = new CartItem();
        item.setGame(game);

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));
        when(cartItemRepository.findByClient_ClientId(clientId))
                .thenReturn(List.of(item));
        when(gameKeyRepository.findByGame_GameIdAndStatus(
                10L, KeyStatus.available))
                .thenReturn(List.of(key));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.findById(0L))
                .thenAnswer(inv -> {
                    Order order = new Order();
                    order.setTotalAmount(new BigDecimal("29.99"));
                    return Optional.of(order);
                });
        when(orderItemRepository.findByOrder_OrderId(0L))
                .thenReturn(List.of());
        when(orderMapper.toResponse(any(Order.class)))
                .thenReturn(mock(OrderResponse.class));
        when(orderMapper.toItemResponseList(anyList()))
                .thenReturn(List.of());

        assertNotNull(orderService.createFromCart(clientId));

        verify(orderItemRepository).save(any());
        verify(cartItemRepository)
                .deleteByClient_ClientId(clientId);
    }

    /* Positive. Sukuriamas uzsakymas su dlc */
    @Test
    void createFromCart_shouldCreateOrderWithDlc() {
        Long clientId = 1L;

        ClientProfile client = new ClientProfile();
        Dlc dlc = new Dlc();
        dlc.setDlcId(20L);
        dlc.setPrice(new BigDecimal("9.99"));

        DlcKey key = new DlcKey();
        CartItem item = new CartItem();
        item.setDlc(dlc);

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));
        when(cartItemRepository.findByClient_ClientId(clientId))
                .thenReturn(List.of(item));
        when(dlcKeyRepository.findByDlc_DlcIdAndStatus(
                20L, KeyStatus.available))
                .thenReturn(List.of(key));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.findById(0L))
                .thenAnswer(inv -> {
                    Order order = new Order();
                    order.setTotalAmount(new BigDecimal("9.99"));
                    return Optional.of(order);
                });
        when(orderItemRepository.findByOrder_OrderId(0L))
                .thenReturn(List.of());
        when(orderMapper.toResponse(any(Order.class)))
                .thenReturn(mock(OrderResponse.class));
        when(orderMapper.toItemResponseList(anyList()))
                .thenReturn(List.of());

        assertNotNull(orderService.createFromCart(clientId));

        verify(orderItemRepository).save(any());
        verify(cartItemRepository)
                .deleteByClient_ClientId(clientId);
    }

}
