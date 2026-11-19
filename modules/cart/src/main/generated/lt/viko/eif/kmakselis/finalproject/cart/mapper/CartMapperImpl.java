package lt.viko.eif.kmakselis.finalproject.cart.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemResponse;
import lt.viko.eif.kmakselis.finalproject.cart.entity.CartItem;
import lt.viko.eif.kmakselis.finalproject.game.entity.Dlc;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-19T14:20:03+0200",
    comments = "version: 1.7.0.Beta1, compiler: javac, environment: Java 25.0.3 (Eclipse Adoptium)"
)
@Component
public class CartMapperImpl implements CartMapper {

    @Override
    public CartItemResponse toResponse(CartItem cartItem) {
        if ( cartItem == null ) {
            return null;
        }

        Long gameId = null;
        String gameTitle = null;
        BigDecimal price = null;
        Long dlcId = null;
        String dlcTitle = null;
        Long cartItemId = null;
        LocalDateTime addedAt = null;

        gameId = cartItemGameGameId( cartItem );
        gameTitle = cartItemGameTitle( cartItem );
        price = cartItemGamePrice( cartItem );
        dlcId = cartItemDlcDlcId( cartItem );
        dlcTitle = cartItemDlcTitle( cartItem );
        cartItemId = cartItem.getCartItemId();
        addedAt = cartItem.getAddedAt();

        CartItemResponse cartItemResponse = new CartItemResponse( cartItemId, gameId, gameTitle, dlcId, dlcTitle, price, addedAt );

        return cartItemResponse;
    }

    @Override
    public List<CartItemResponse> toResponseList(List<CartItem> cartItems) {
        if ( cartItems == null ) {
            return null;
        }

        List<CartItemResponse> list = new ArrayList<CartItemResponse>( cartItems.size() );
        for ( CartItem cartItem : cartItems ) {
            list.add( toResponse( cartItem ) );
        }

        return list;
    }

    private Long cartItemGameGameId(CartItem cartItem) {
        Game game = cartItem.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getGameId();
    }

    private String cartItemGameTitle(CartItem cartItem) {
        Game game = cartItem.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getTitle();
    }

    private BigDecimal cartItemGamePrice(CartItem cartItem) {
        Game game = cartItem.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getPrice();
    }

    private Long cartItemDlcDlcId(CartItem cartItem) {
        Dlc dlc = cartItem.getDlc();
        if ( dlc == null ) {
            return null;
        }
        return dlc.getDlcId();
    }

    private String cartItemDlcTitle(CartItem cartItem) {
        Dlc dlc = cartItem.getDlc();
        if ( dlc == null ) {
            return null;
        }
        return dlc.getTitle();
    }
}
