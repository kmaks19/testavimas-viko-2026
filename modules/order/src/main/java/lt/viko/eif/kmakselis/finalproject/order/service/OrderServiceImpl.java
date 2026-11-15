package lt.viko.eif.kmakselis.finalproject.order.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.cart.entity.CartItem;
import lt.viko.eif.kmakselis.finalproject.cart.repository.CartItemRepository;
import lt.viko.eif.kmakselis.finalproject.game.entity.DlcKey;
import lt.viko.eif.kmakselis.finalproject.game.entity.GameKey;
import lt.viko.eif.kmakselis.finalproject.game.entity.KeyStatus;
import lt.viko.eif.kmakselis.finalproject.order.dto.OrderResponse;
import lt.viko.eif.kmakselis.finalproject.order.entity.Order;
import lt.viko.eif.kmakselis.finalproject.order.entity.OrderItem;
import lt.viko.eif.kmakselis.finalproject.order.entity.OrderStatus;
import lt.viko.eif.kmakselis.finalproject.order.mapper.OrderMapper;
import lt.viko.eif.kmakselis.finalproject.order.repository.OrderItemRepository;
import lt.viko.eif.kmakselis.finalproject.order.repository.OrderRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.DlcKeyRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.GameKeyRepository;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.user.repository.ClientProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementation of {@link OrderService}.
 * Creates orders from cart items and assigns available game/DLC keys.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final ClientProfileRepository clientProfileRepository;
    private final GameKeyRepository gameKeyRepository;
    private final DlcKeyRepository dlcKeyRepository;
    private final OrderMapper orderMapper;

    @Override
    public OrderResponse findById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order with id " + id + " not found"));
        List<OrderItem> items = orderItemRepository.findByOrder_OrderId(id);
        OrderResponse response = orderMapper.toResponse(order);
        return new OrderResponse(
                response.orderId(),
                response.clientId(),
                response.orderDate(),
                response.totalAmount(),
                response.status(),
                orderMapper.toItemResponseList(items)
        );
    }

    @Override
    public List<OrderResponse> findByClientId(Long clientId) {
        return orderRepository.findByClient_ClientId(clientId).stream()
                .map(order -> findById(order.getOrderId()))
                .toList();
    }

    @Override
    public OrderResponse createFromCart(Long clientId) {
        ClientProfile client = clientProfileRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client with id " + clientId + " not found"));
        List<CartItem> cartItems = cartItemRepository.findByClient_ClientId(clientId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setClient(client);
        order.setTotalAmount(BigDecimal.ZERO);
        order = orderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);

            if (cartItem.getGame() != null) {
                List<GameKey> keys = gameKeyRepository.findByGame_GameIdAndStatus(
                        cartItem.getGame().getGameId(), KeyStatus.available);
                if (keys.isEmpty()) {
                    throw new RuntimeException("No available keys for game: " + cartItem.getGame().getTitle());
                }
                orderItem.setGameKey(keys.getFirst());
                orderItem.setPurchasePrice(cartItem.getGame().getPrice());
                total = total.add(cartItem.getGame().getPrice());
            } else {
                List<DlcKey> keys = dlcKeyRepository.findByDlc_DlcIdAndStatus(
                        cartItem.getDlc().getDlcId(), KeyStatus.available
                );
                if (keys.isEmpty()) {
                    throw new RuntimeException("No available keys for dlc: " + cartItem.getDlc().getTitle());
                }
                orderItem.setDlcKey(keys.getFirst());
                orderItem.setPurchasePrice(cartItem.getDlc().getPrice());
                total = total.add(cartItem.getDlc().getPrice());
            }
            orderItemRepository.save(orderItem);
        }
        order.setTotalAmount(total);
        orderRepository.save(order);
        cartItemRepository.deleteByClient_ClientId(clientId);

        return findById(order.getOrderId());
    }

    @Override
    public void updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order with id " + id + " not found"));
        order.setStatus(OrderStatus.valueOf(status));
        orderRepository.save(order);
    }
}
