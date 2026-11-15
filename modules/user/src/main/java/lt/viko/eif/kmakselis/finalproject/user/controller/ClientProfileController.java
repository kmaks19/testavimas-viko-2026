package lt.viko.eif.kmakselis.finalproject.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileResponse;
import lt.viko.eif.kmakselis.finalproject.user.service.ClientProfileService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for client profiles.
 * Manages client profile data at /api/profiles endpoint.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/profiles/")
@RequiredArgsConstructor
public class ClientProfileController {

    private final ClientProfileService clientProfileService;

    /**
     * Gets a client profile by its ID.
     *
     * @param id the client profile ID
     * @return the profile with HATEOAS links
     */
    @GetMapping("/{id}")
    public EntityModel<ClientProfileResponse> getById(@PathVariable("id") Long id) {
        ClientProfileResponse profile = clientProfileService.findById(id);

        return EntityModel.of(
                profile,
                linkTo(methodOn(ClientProfileController.class).getById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getById(profile.userId())).withRel("user"),
                linkTo(methodOn(ClientProfileController.class).getAll()).withRel("profiles")
        );
    }

    /**
     * Gets a client profile by user ID.
     *
     * @param userId the user ID to look up
     * @return the profile linked to that user
     */
    @GetMapping("/user/{userId}")
    public EntityModel<ClientProfileResponse> getByUserId(@PathVariable("userId") Long userId) {
        ClientProfileResponse profile = clientProfileService.findByUserId(userId);

        return EntityModel.of(
                profile,
                linkTo(methodOn(ClientProfileController.class).getById(profile.clientId())).withSelfRel(),
                linkTo(methodOn(UserController.class).getById(profile.userId())).withRel("user"),
                linkTo(methodOn(ClientProfileController.class).getAll()).withRel("profiles")
        );
    }

    /**
     * Returns all client profiles.
     *
     * @return collection of all profiles
     */
    @GetMapping
    public CollectionModel<EntityModel<ClientProfileResponse>> getAll() {
        List<EntityModel<ClientProfileResponse>> clients = clientProfileService.findAll().stream()
                .map(client -> EntityModel.of(
                        client,
                        linkTo(methodOn(ClientProfileController.class).getById(client.clientId())).withSelfRel(),
                        linkTo(methodOn(ClientProfileController.class).getAll()).withRel("clients")
                )).toList();
        return CollectionModel.of(
                clients,
                linkTo(methodOn(ClientProfileController.class).getAll()).withSelfRel()
        );
    }

    /**
     * Creates a client profile for a given user.
     *
     * @param userId the user to create a profile for
     * @param request the profile data
     * @return the created profile with 201 status
     */
    @PostMapping("/user/{userId}")
    public ResponseEntity<EntityModel<ClientProfileResponse>> create(
            @PathVariable("userId") Long userId,
            @Valid @RequestBody ClientProfileRequest request
    ) {
        ClientProfileResponse created = clientProfileService.create(userId, request);

        EntityModel<ClientProfileResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(ClientProfileController.class).getById(created.clientId())).withSelfRel(),
                linkTo(methodOn(ClientProfileController.class).getAll()).withRel("profiles"),
                linkTo(methodOn(UserController.class).getById(created.userId())).withRel("user")
        );

        return ResponseEntity
                .created(linkTo(methodOn(ClientProfileController.class).getById(created.clientId())).toUri())
                .body(model);
    }

    /**
     * Updates a client profile.
     *
     * @param id the profile ID to update
     * @param request the updated profile data
     * @return the updated profile
     */
    @PutMapping("/{id}")
    public EntityModel<ClientProfileResponse> update(
        @PathVariable("id") Long id,
        @Valid @RequestBody ClientProfileRequest request
    ) {
        ClientProfileResponse updated = clientProfileService.update(id, request);

        return EntityModel.of(
                updated,
                linkTo(methodOn(ClientProfileController.class).getById(updated.clientId())).withSelfRel(),
                linkTo(methodOn(ClientProfileController.class).getAll()).withRel("clients"),
                linkTo(methodOn(UserController.class).getById(updated.userId())).withRel("user")
        );
    }

    /**
     * Deletes a client profile.
     *
     * @param id the profile ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        clientProfileService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
