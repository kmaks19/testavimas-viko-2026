package lt.viko.eif.kmakselis.finalproject.order.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentRequest;
import lt.viko.eif.kmakselis.finalproject.order.dto.PaymentResponse;
import lt.viko.eif.kmakselis.finalproject.order.service.PaymentService;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for payments.
 * Handles payment creation and lookup at /api/payments.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Gets the payment for a specific order.
     *
     * @param orderId the order ID to look up the payment for
     * @return the payment with HATEOAS links
     */
    @GetMapping("/order/{orderId}")
    public EntityModel<PaymentResponse> getByOrderId(@PathVariable("orderId") Long orderId) {

        PaymentResponse payment = paymentService.findByOrderId(orderId);

        return EntityModel.of(
                payment,
                linkTo(methodOn(PaymentController.class).getByOrderId(orderId)).withSelfRel(),
                linkTo(methodOn(OrderController.class).getById(orderId)).withRel("order")
        );
    }

    /**
     * Creates a payment for an order.
     *
     * @param request contains the order ID and payment method
     * @return the created payment with 201 status
     */
    @PostMapping
    public ResponseEntity<EntityModel<PaymentResponse>> create(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse created = paymentService.create(request);

        EntityModel<PaymentResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(PaymentController.class).getByOrderId(created.orderId())).withSelfRel(),
                linkTo(methodOn(OrderController.class).getById(created.orderId())).withRel("order")
        );

        return ResponseEntity
                .created(linkTo(methodOn(PaymentController.class).getByOrderId(created.orderId())).toUri())
                .body(model);
    }


}
