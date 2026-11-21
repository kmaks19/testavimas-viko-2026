package lt.viko.eif.kmakselis.finalproject.order.controller;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.order.dto.OrderResponse;
import lt.viko.eif.kmakselis.finalproject.order.service.OrderService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for order operations.
 * Handles order creation, retrieval, and status updates at /api/orders.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/orders/")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Gets an order by its ID.
     *
     * @param id the order ID
     * @return the order with HATEOAS links
     */
    @GetMapping("/{id}")
    public EntityModel<OrderResponse> getById(@PathVariable("id") Long id) {
        OrderResponse order = orderService.findById(id);

        return EntityModel.of(
                order,
                linkTo(methodOn(OrderController.class).getById(id)).withSelfRel(),
                linkTo(methodOn(OrderController.class).getByClientId(order.clientId())).withRel("client-orders")
        );
    }

    /**
     * Gets all orders for a specific client.
     *
     * @param clientId the client ID
     * @return collection of orders for that client
     */
    @GetMapping("/client/{clientId}")
    public CollectionModel<EntityModel<OrderResponse>> getByClientId(@PathVariable("clientId") Long clientId) {

        List<EntityModel<OrderResponse>> orders = orderService.findByClientId(clientId).stream()
                .map(order -> EntityModel.of(
                        order,
                        linkTo(methodOn(OrderController.class).getById(order.orderId())).withSelfRel()
                )).toList();

        return CollectionModel.of(
                orders,
                linkTo(methodOn(OrderController.class).getByClientId(clientId)).withSelfRel()
        );
    }

    /**
     * Creates a new order from the client's cart.
     *
     * @param clientId the client placing the order
     * @return the created order with 201 status
     */
    @PostMapping("/{clientId}")
    public ResponseEntity<EntityModel<OrderResponse>> create(@PathVariable("clientId") Long clientId) {
        OrderResponse created = orderService.createFromCart(clientId);

        EntityModel<OrderResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(OrderController.class).getById(created.orderId())).withSelfRel(),
                linkTo(methodOn(OrderController.class).getByClientId(clientId)).withRel("client-orders")
        );

        return ResponseEntity
                .created(linkTo(methodOn(OrderController.class).getById(created.orderId())).toUri())
                .body(model);
    }

    /**
     * Updates the status of an order (e.g. pending, paid, completed).
     *
     * @param id the order ID
     * @param status the new status value
     * @return the updated order
     */
    @PatchMapping("/{id}/status")
    public EntityModel<OrderResponse> updateStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") String status
    ) {

        orderService.updateStatus(id, status);

        OrderResponse updated = orderService.findById(id);

        return EntityModel.of(
                updated,
                linkTo(methodOn(OrderController.class).getById(id)).withSelfRel(),
                linkTo(methodOn(OrderController.class).getByClientId(updated.clientId())).withRel("client-orders")
        );

    }
}
