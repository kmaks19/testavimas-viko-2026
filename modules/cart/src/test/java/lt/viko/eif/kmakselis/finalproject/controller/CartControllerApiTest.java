
package lt.viko.eif.kmakselis.finalproject.controller;

import lt.viko.eif.kmakselis.finalproject.cart.controller.CartController;
import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemRequest;
import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemResponse;
import lt.viko.eif.kmakselis.finalproject.cart.service.CartService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CartControllerApiTest {

    @Mock
    private CartService cartService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CartController controller = new CartController(cartService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void getCart_shouldReturn200WhenCartEmpty() throws Exception {

        Long clientId = 1L;

        when(cartService.findByClientId(clientId))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/carts/{clientId}", clientId))
                .andDo(print())
                .andExpect(status().isOk());

        verify(cartService).findByClientId(clientId);
    }


    @Test
    void getCart_shouldReturnCartItems() throws Exception {

        Long clientId = 1L;

        CartItemResponse response = new CartItemResponse(
                10L,
                5L,
                "Minecraft",
                null,
                null,
                new BigDecimal("19.99"),
                LocalDateTime.now()
        );

        when(cartService.findByClientId(clientId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/carts/{clientId}", clientId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("Minecraft")
                ));

        verify(cartService).findByClientId(clientId);
    }

    @Test
    void addItem_shouldReturnCreatedWhenGameAdded() throws Exception {

        Long clientId = 1L;
        Long gameId = 5L;

        CartItemResponse response = new CartItemResponse(
                10L,
                gameId,
                "Minecraft",
                null,
                null,
                new BigDecimal("19.99"),
                LocalDateTime.now()
        );

        when(cartService.addItem(
                eq(clientId),
                any(CartItemRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/carts/{clientId}", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                      "gameId": 5,
                      "dlcId": null
                    }
                    """))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(content().string(
                        containsString("Minecraft")
                ));

        verify(cartService).addItem(
                eq(clientId),
                argThat(request ->
                        request.gameId().equals(gameId)
                                && request.dlcId() == null
                )
        );
    }

    @Test
    void removeItem_shouldReturnNoContent() throws Exception {

        Long cartItemId = 10L;

        mockMvc.perform(delete("/api/carts/item/{cartItemId}", cartItemId))
                .andDo(print())
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(cartService, times(1)).removeItem(cartItemId);
    }

    @Test
    void clearCart_shouldReturnNoContent() throws Exception {

        Long clientId = 1L;

        mockMvc.perform(delete("/api/carts/{clientId}", clientId))
                .andDo(print())
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(cartService, times(1)).clearCart(clientId);
    }


}

