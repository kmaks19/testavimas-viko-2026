
package lt.viko.eif.kmakselis.finalproject.cart.service;

import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemResponse;
import lt.viko.eif.kmakselis.finalproject.cart.entity.CartItem;
import lt.viko.eif.kmakselis.finalproject.cart.repository.CartItemRepository;
import lt.viko.eif.kmakselis.finalproject.game.entity.Dlc;
import lt.viko.eif.kmakselis.finalproject.game.repository.DlcRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.GameRepository;
import lt.viko.eif.kmakselis.finalproject.user.repository.ClientProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemRequest;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;

import java.util.Optional;

import lt.viko.eif.kmakselis.finalproject.cart.mapper.CartMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private CartMapper cartMapper;

    @InjectMocks
    private CartServiceImpl cartService;

    @Mock
    private ClientProfileRepository clientProfileRepository;

    @Mock
    private GameRepository gameRepository;

    @Mock
    private DlcRepository dlcRepository;

    /* Happy Path */
    @Test
    void clearCart_shouldDeleteAllClientItems() {

        Long clientId = 1L;

        cartService.clearCart(clientId);

        verify(cartItemRepository, times(1))
                .deleteByClient_ClientId(clientId);
    }


    /* Happy Path */
    @Test
    void removeItem_shouldDeleteExistingItem() {

        Long cartItemId = 1L;
        when(cartItemRepository.existsById(cartItemId))
                .thenReturn(true);


        cartService.removeItem(cartItemId);


        verify(cartItemRepository, times(1))
                .deleteById(cartItemId);
    }


    /* Edge Test. Klientui be prekiu turi buti tusicas krepselis */
    @Test
    void findByClientId_shouldReturnEmptyList() {

        Long clientId = 1L;

        when(cartItemRepository.findByClient_ClientId(clientId))
                .thenReturn(Collections.emptyList());

        when(cartMapper.toResponseList(Collections.emptyList()))
                .thenReturn(Collections.emptyList());

        var result = cartService.findByClientId(clientId);

        assertTrue(result.isEmpty());

        verify(cartItemRepository, times(1))
                .findByClient_ClientId(clientId);
    }


    /* Negative Test */
    @Test
    void removeItem_shouldThrowWhenItemNotFound() {

        Long cartItemId = 999L;

        when(cartItemRepository.existsById(cartItemId))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.removeItem(cartItemId)
        );

        assertEquals(
                "Cart item not found by id: 999",
                exception.getMessage()
        );

        verify(cartItemRepository, never())
                .deleteById(cartItemId);
    }

    /* Happy Path */
    @Test
    void findByClientId_shouldReturnCartItems() {

        Long clientId = 1L;

        CartItem cartItem = new CartItem();
        cartItem.setCartItemId(10L);

        CartItemResponse response = new CartItemResponse(
                10L,
                5L,
                "Minecraft",
                null,
                null,
                new BigDecimal("19.99"),
                LocalDateTime.now()
        );

        List<CartItem> cartItems = List.of(cartItem);
        List<CartItemResponse> responses = List.of(response);

        when(cartItemRepository.findByClient_ClientId(clientId))
                .thenReturn(cartItems);

        when(cartMapper.toResponseList(cartItems))
                .thenReturn(responses);

        List<CartItemResponse> result =
                cartService.findByClientId(clientId);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).cartItemId());
        assertEquals("Minecraft", result.get(0).gameTitle());
        assertEquals(new BigDecimal("19.99"), result.get(0).price());

        verify(cartItemRepository, times(1))
                .findByClient_ClientId(clientId);

        verify(cartMapper, times(1))
                .toResponseList(cartItems);
    }


    /* Happy Path */
    @Test
    void addItem_shouldAddGameToCart() {

        Long clientId = 1L;
        Long gameId = 5L;

        CartItemRequest request = new CartItemRequest(gameId, null);

        ClientProfile client = new ClientProfile();
        Game game = new Game();

        CartItem savedItem = new CartItem();
        savedItem.setCartItemId(10L);
        savedItem.setClient(client);
        savedItem.setGame(game);

        CartItemResponse response = new CartItemResponse(
                10L,
                gameId,
                "Minecraft",
                null,
                null,
                new BigDecimal("19.99"),
                LocalDateTime.now()
        );

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));

        when(gameRepository.findById(gameId))
                .thenReturn(Optional.of(game));

        when(cartItemRepository.save(any(CartItem.class)))
                .thenReturn(savedItem);

        when(cartMapper.toResponse(savedItem))
                .thenReturn(response);

        CartItemResponse result = cartService.addItem(clientId, request);

        assertEquals(10L, result.cartItemId());
        assertEquals(gameId, result.gameId());
        assertEquals("Minecraft", result.gameTitle());

        verify(clientProfileRepository).findById(clientId);
        verify(gameRepository).findById(gameId);
        verify(cartItemRepository).save(any(CartItem.class));
        verify(cartMapper).toResponse(savedItem);
    }


    /* Happy Path */
    @Test
    void addItem_shouldAddDlcToCart() {

        Long clientId = 1L;
        Long dlcId = 7L;

        CartItemRequest request = new CartItemRequest(null, dlcId);

        ClientProfile client = new ClientProfile();
        Dlc dlc = new Dlc();

        CartItem savedItem = new CartItem();
        savedItem.setCartItemId(11L);
        savedItem.setClient(client);
        savedItem.setDlc(dlc);

        CartItemResponse response = new CartItemResponse(
                11L,
                null,
                null,
                dlcId,
                "Extra Content",
                new BigDecimal("9.99"),
                LocalDateTime.now()
        );

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));

        when(dlcRepository.findById(dlcId))
                .thenReturn(Optional.of(dlc));

        when(cartItemRepository.save(any(CartItem.class)))
                .thenReturn(savedItem);

        when(cartMapper.toResponse(savedItem))
                .thenReturn(response);

        CartItemResponse result = cartService.addItem(clientId, request);

        assertEquals(11L, result.cartItemId());
        assertEquals(dlcId, result.dlcId());
        assertEquals("Extra Content", result.dlcTitle());

        verify(clientProfileRepository).findById(clientId);
        verify(dlcRepository).findById(dlcId);
        verify(cartItemRepository).save(any(CartItem.class));
        verify(cartMapper).toResponse(savedItem);
    }


    /* Negative */
    @Test
    void addItem_shouldThrowWhenClientNotFound() {

        Long clientId = 999L;
        Long gameId = 5L;

        CartItemRequest request = new CartItemRequest(gameId, null);

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.addItem(clientId, request)
        );

        assertEquals(
                "Client not found by id: 999",
                exception.getMessage()
        );

        verify(clientProfileRepository, times(1))
                .findById(clientId);

        verifyNoInteractions(
                gameRepository,
                dlcRepository,
                cartItemRepository,
                cartMapper
        );
    }


    /* Negative */
    @Test
    void addItem_shouldThrowWhenNoGameOrDlcProvided() {

        Long clientId = 1L;
        CartItemRequest request = new CartItemRequest(null, null);

        ClientProfile client = new ClientProfile();

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.addItem(clientId, request)
        );

        assertEquals(
                "Either gameId or dlcId must be provided",
                exception.getMessage()
        );

        verify(clientProfileRepository).findById(clientId);

        verifyNoInteractions(
                gameRepository,
                dlcRepository,
                cartItemRepository,
                cartMapper
        );
    }

    /* Negative */
    @Test
    void addItem_shouldThrowWhenGameNotFound() {

        Long clientId = 1L;
        Long gameId = 999L;

        CartItemRequest request = new CartItemRequest(gameId, null);
        ClientProfile client = new ClientProfile();

        when(clientProfileRepository.findById(clientId))
                .thenReturn(Optional.of(client));

        when(gameRepository.findById(gameId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.addItem(clientId, request)
        );

        assertEquals(
                "Game not found by id: 999",
                exception.getMessage()
        );

        verify(clientProfileRepository).findById(clientId);
        verify(gameRepository).findById(gameId);

        verify(cartItemRepository, never())
                .save(any(CartItem.class));

        verifyNoInteractions(dlcRepository, cartMapper);
    }







}
