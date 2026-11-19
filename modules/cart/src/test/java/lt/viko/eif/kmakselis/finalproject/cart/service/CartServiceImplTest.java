
package lt.viko.eif.kmakselis.finalproject.cart.service;

import lt.viko.eif.kmakselis.finalproject.cart.repository.CartItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    @Test
    void clearCart_shouldDeleteAllClientItems() {
        // Arrange
        Long clientId = 1L;

        // Act
        cartService.clearCart(clientId);

        // Assert
        verify(cartItemRepository, times(1))
                .deleteByClient_ClientId(clientId);
    }
}
