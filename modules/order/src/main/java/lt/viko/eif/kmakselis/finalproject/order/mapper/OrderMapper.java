package lt.viko.eif.kmakselis.finalproject.order.mapper;

import lt.viko.eif.kmakselis.finalproject.order.dto.OrderItemResponse;
import lt.viko.eif.kmakselis.finalproject.order.dto.OrderResponse;
import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentResponse;
import lt.viko.eif.kmakselis.finalproject.order.entity.Order;
import lt.viko.eif.kmakselis.finalproject.order.entity.OrderItem;
import lt.viko.eif.kmakselis.finalproject.order.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for order-related entities.
 * Converts Order, OrderItem, and Payment entities to response DTOs.
 *
 * @author kmakselis
 */
@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "client.clientId", target = "clientId")
    @Mapping(target = "items", ignore = true)
    OrderResponse toResponse(Order order);

    @Mapping(source = "gameKey.game.title", target = "gameTitle")
    @Mapping(source = "dlcKey.dlc.title", target = "dlcTitle")
    @Mapping(
            source = "gameKey.keyValue",
            target = "keyValue",
            defaultExpression = "java(orderItem.getDlcKey() != null ? orderItem.getDlcKey().getKeyValue() : null)"
    )
    OrderItemResponse toResponse(OrderItem orderItem);

    List<OrderItemResponse> toItemResponseList(List<OrderItem> orderItems);

    @Mapping(source = "order.orderId", target = "orderId")
    PaymentResponse toResponse(Payment payment);
}
