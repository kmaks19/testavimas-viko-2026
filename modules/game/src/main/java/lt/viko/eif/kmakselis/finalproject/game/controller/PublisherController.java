package lt.viko.eif.kmakselis.finalproject.game.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherResponse;
import lt.viko.eif.kmakselis.finalproject.game.service.PublisherService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for managing publishers.
 * Exposes CRUD endpoints under /api/publishers.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {

    private final PublisherService publisherService;

    /**
     * Gets a publisher by ID.
     *
     * @param id the publisher ID
     * @return the publisher with HATEOAS links
     */
    @GetMapping("/{id}")
    public EntityModel<PublisherResponse> getById(@PathVariable("id") Long id) {
        PublisherResponse publisher = publisherService.findById(id);

        return EntityModel.of(
                publisher,
                linkTo(methodOn(PublisherController.class).getById(id)).withSelfRel()
        );
    }

    /**
     * Returns all publishers.
     *
     * @return collection of publishers
     */
    @GetMapping
    public CollectionModel<EntityModel<PublisherResponse>> getAll() {
        List<EntityModel<PublisherResponse>> publishers = publisherService.findAll().stream()
                .map(publisher -> EntityModel.of(
                        publisher,
                        linkTo(methodOn(PublisherController.class).getById(publisher.publisherId())).withSelfRel(),
                        linkTo(methodOn(PublisherController.class).getAll()).withRel("publishers")
                )).toList();
        return CollectionModel.of(
                publishers,
                linkTo(methodOn(PublisherController.class).getAll()).withSelfRel()
        );
    }

    /**
     * Creates a new publisher.
     *
     * @param request the publisher data
     * @return the created publisher with 201 status
     */
    @PostMapping
    public ResponseEntity<EntityModel<PublisherResponse>> create(@Valid @RequestBody PublisherRequest request) {
        PublisherResponse created = publisherService.create(request);

        EntityModel<PublisherResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(PublisherController.class).getById(created.publisherId())).withSelfRel(),
                linkTo(methodOn(PublisherController.class).getAll()).withRel("publishers")
        );

        return ResponseEntity
                .created(linkTo(methodOn(PublisherController.class).getById(created.publisherId())).toUri())
                .body(model);
    }

    /**
     * Updates a publisher.
     *
     * @param id the publisher ID
     * @param request the updated publisher data
     * @return the updated publisher
     */
    @PutMapping("/{id}")
    public EntityModel<PublisherResponse> update(@PathVariable("id") Long id, @Valid @RequestBody PublisherRequest request) {
        PublisherResponse updated = publisherService.update(id, request);

        return EntityModel.of(
                updated,
                linkTo(methodOn(PublisherController.class).getById(updated.publisherId())).withSelfRel(),
                linkTo(methodOn(PublisherController.class).getAll()).withRel("publishers")
        );
    }

    /**
     * Deletes a publisher by ID.
     *
     * @param id the publisher ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        publisherService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
