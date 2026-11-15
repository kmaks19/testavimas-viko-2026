package lt.viko.eif.kmakselis.finalproject.cart.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemRequest;
import lt.viko.eif.kmakselis.finalproject.cart.dto.CartItemResponse;
import lt.viko.eif.kmakselis.finalproject.cart.service.CartService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for shopping cart operations.
 * Lets clients view, add, and remove items from their cart at /api/carts.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/carts/")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * Gets all items in a client's cart.
     *
     * @param clientId the client whose cart to fetch
     * @return collection of cart items
     */
    @GetMapping("/{clientId}")
    public CollectionModel<EntityModel<CartItemResponse>> getCart(@PathVariable("clientId") Long clientId) {

        List<EntityModel<CartItemResponse>> items = cartService.findByClientId(clientId).stream()
                .map(item -> EntityModel.of(
                        item,
                        linkTo(methodOn(CartController.class).getCart(clientId)).withSelfRel()
                )).toList();

        return CollectionModel.of(
                items,
                linkTo(methodOn(CartController.class).getCart(clientId)).withSelfRel()
        );
    }

    /**
     * Adds a game or DLC to the client's cart.
     *
     * @param clientId the client adding the item
     * @param request contains gameId or dlcId to add
     * @return the created cart item with 201 status
     */
    @PostMapping("/{clientId}")
    public ResponseEntity<EntityModel<CartItemResponse>> addItem(
            @PathVariable("clientId") Long clientId,
            @Valid @RequestBody CartItemRequest request
    ) {
        CartItemResponse created = cartService.addItem(clientId, request);

        EntityModel<CartItemResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(CartController.class).getCart(clientId)).withSelfRel(),
                linkTo(methodOn(CartController.class).getCart(clientId)).withRel("items")
        );

        return ResponseEntity
                .created(linkTo(methodOn(CartController.class).getCart(clientId)).toUri())
                .body(model);
    }

    /**
     * Removes a single item from the cart.
     *
     * @param cartItemId the cart item ID to remove
     * @return 204 No Content
     */
    @DeleteMapping("/item/{cartItemId}")
    public ResponseEntity<Void> removeItem(
            @PathVariable("cartItemId") Long cartItemId
    ) {
        cartService.removeItem(cartItemId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Clears all items from a client's cart.
     *
     * @param clientId the client whose cart to clear
     * @return 204 No Content
     */
    @DeleteMapping("/{clientId}")
    public ResponseEntity<Void> clearCart(
            @PathVariable("clientId") Long clientId
    ) {
        cartService.clearCart(clientId);
        return ResponseEntity.noContent().build();
    }
}
