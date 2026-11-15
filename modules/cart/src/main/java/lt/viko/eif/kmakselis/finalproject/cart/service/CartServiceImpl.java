package lt.viko.eif.kmakselis.finalproject.cart.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemRequest;
import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemResponse;
import lt.viko.eif.kmakselis.finalproject.cart.entity.CartItem;
import lt.viko.eif.kmakselis.finalproject.cart.mapper.CartMapper;
import lt.viko.eif.kmakselis.finalproject.cart.repository.CartItemRepository;
import lt.viko.eif.kmakselis.finalproject.game.entity.Dlc;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import lt.viko.eif.kmakselis.finalproject.game.repository.DlcRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.GameRepository;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.user.repository.ClientProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link CartService}.
 * Handles cart logic, including adding games or DLCs to the cart.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final ClientProfileRepository clientProfileRepository;
    private final GameRepository gameRepository;
    private final DlcRepository dlcRepository;
    private final CartMapper cartMapper;

    @Override
    public List<CartItemResponse> findByClientId(Long clientId) {
        return cartMapper.toResponseList(cartItemRepository.findByClient_ClientId(clientId));
    }

    @Override
    public CartItemResponse addItem(Long clientId, CartItemRequest request) {
        ClientProfile client = clientProfileRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found by id: " + clientId));
        CartItem cartItem = new CartItem();
        cartItem.setClient(client);

        if (request.gameId() != null) {
            Game game = gameRepository.findById(request.gameId())
                    .orElseThrow(() -> new RuntimeException("Game not found by id: " + request.gameId()));
            cartItem.setGame(game);
        } else if (request.dlcId() != null) {
            Dlc dlc = dlcRepository.findById(request.dlcId())
                    .orElseThrow(() -> new RuntimeException("Dlc not found by id: " + request.dlcId()));
            cartItem.setDlc(dlc);
        } else {
            throw new RuntimeException("Either gameId or dlcId must be provided");
        }

        return cartMapper.toResponse(cartItemRepository.save(cartItem));
    }

    @Override
    public void removeItem(Long cartItemId) {
        if (!cartItemRepository.existsById(cartItemId)) {
            throw new RuntimeException("Cart item not found by id: " + cartItemId);
        }
        cartItemRepository.deleteById(cartItemId);
    }

    @Override
    public void clearCart(Long clientId) {
        cartItemRepository.deleteByClient_ClientId(clientId);
    }
}
