package lt.viko.eif.kmakselis.finalproject.cart.mapper;


import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemResponse;
import lt.viko.eif.kmakselis.finalproject.cart.entity.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting CartItem entities to DTOs.
 *
 * @author kmakselis
 */
@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(source = "game.gameId", target = "gameId")
    @Mapping(source = "game.title", target = "gameTitle")
    @Mapping(source = "game.price", target = "price")
    @Mapping(source = "dlc.dlcId", target = "dlcId")
    @Mapping(source = "dlc.title", target = "dlcTitle")
    CartItemResponse toResponse(CartItem cartItem);

    List<CartItemResponse> toResponseList(List<CartItem> cartItems);
}


