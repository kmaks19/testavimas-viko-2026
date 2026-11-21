package lt.viko.eif.kmakselis.finalproject.order.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import lt.viko.eif.kmakselis.finalproject.game.entity.Dlc;
import lt.viko.eif.kmakselis.finalproject.game.entity.DlcKey;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import lt.viko.eif.kmakselis.finalproject.game.entity.GameKey;
import lt.viko.eif.kmakselis.finalproject.order.dto.OrderItemResponse;
import lt.viko.eif.kmakselis.finalproject.order.dto.OrderResponse;
import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentResponse;
import lt.viko.eif.kmakselis.finalproject.order.entity.Order;
import lt.viko.eif.kmakselis.finalproject.order.entity.OrderItem;
import lt.viko.eif.kmakselis.finalproject.order.entity.Payment;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-19T15:12:16+0200",
    comments = "version: 1.7.0.Beta1, compiler: javac, environment: Java 25.0.3 (Eclipse Adoptium)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderResponse toResponse(Order order) {
        if ( order == null ) {
            return null;
        }

        Long clientId = null;
        Long orderId = null;
        LocalDateTime orderDate = null;
        BigDecimal totalAmount = null;
        String status = null;

        clientId = orderClientClientId( order );
        orderId = order.getOrderId();
        orderDate = order.getOrderDate();
        totalAmount = order.getTotalAmount();
        if ( order.getStatus() != null ) {
            status = order.getStatus().name();
        }

        List<OrderItemResponse> items = null;

        OrderResponse orderResponse = new OrderResponse( orderId, clientId, orderDate, totalAmount, status, items );

        return orderResponse;
    }

    @Override
    public OrderItemResponse toResponse(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }

        String gameTitle = null;
        String dlcTitle = null;
        String keyValue = null;
        Long orderItemId = null;
        BigDecimal purchasePrice = null;

        gameTitle = orderItemGameKeyGameTitle( orderItem );
        dlcTitle = orderItemDlcKeyDlcTitle( orderItem );
        String keyValue1 = orderItemGameKeyKeyValue( orderItem );
        if ( keyValue1 != null ) {
            keyValue = keyValue1;
        }
        else {
            keyValue = orderItem.getDlcKey() != null ? orderItem.getDlcKey().getKeyValue() : null;
        }
        orderItemId = orderItem.getOrderItemId();
        purchasePrice = orderItem.getPurchasePrice();

        OrderItemResponse orderItemResponse = new OrderItemResponse( orderItemId, gameTitle, dlcTitle, keyValue, purchasePrice );

        return orderItemResponse;
    }

    @Override
    public List<OrderItemResponse> toItemResponseList(List<OrderItem> orderItems) {
        if ( orderItems == null ) {
            return null;
        }

        List<OrderItemResponse> list = new ArrayList<OrderItemResponse>( orderItems.size() );
        for ( OrderItem orderItem : orderItems ) {
            list.add( toResponse( orderItem ) );
        }

        return list;
    }

    @Override
    public PaymentResponse toResponse(Payment payment) {
        if ( payment == null ) {
            return null;
        }

        Long orderId = null;
        Long paymentId = null;
        BigDecimal amount = null;
        String paymentMethod = null;
        String paymentStatus = null;
        LocalDateTime paymentDate = null;
        String transactionId = null;

        orderId = paymentOrderOrderId( payment );
        paymentId = payment.getPaymentId();
        amount = payment.getAmount();
        if ( payment.getPaymentMethod() != null ) {
            paymentMethod = payment.getPaymentMethod().name();
        }
        if ( payment.getPaymentStatus() != null ) {
            paymentStatus = payment.getPaymentStatus().name();
        }
        paymentDate = payment.getPaymentDate();
        transactionId = payment.getTransactionId();

        PaymentResponse paymentResponse = new PaymentResponse( paymentId, orderId, amount, paymentMethod, paymentStatus, paymentDate, transactionId );

        return paymentResponse;
    }

    private Long orderClientClientId(Order order) {
        ClientProfile client = order.getClient();
        if ( client == null ) {
            return null;
        }
        return client.getClientId();
    }

    private String orderItemGameKeyGameTitle(OrderItem orderItem) {
        GameKey gameKey = orderItem.getGameKey();
        if ( gameKey == null ) {
            return null;
        }
        Game game = gameKey.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getTitle();
    }

    private String orderItemDlcKeyDlcTitle(OrderItem orderItem) {
        DlcKey dlcKey = orderItem.getDlcKey();
        if ( dlcKey == null ) {
            return null;
        }
        Dlc dlc = dlcKey.getDlc();
        if ( dlc == null ) {
            return null;
        }
        return dlc.getTitle();
    }

    private String orderItemGameKeyKeyValue(OrderItem orderItem) {
        GameKey gameKey = orderItem.getGameKey();
        if ( gameKey == null ) {
            return null;
        }
        return gameKey.getKeyValue();
    }

    private Long paymentOrderOrderId(Payment payment) {
        Order order = payment.getOrder();
        if ( order == null ) {
            return null;
        }
        return order.getOrderId();
    }
}
