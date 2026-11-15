package lt.viko.eif.kmakselis.finalproject.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserCreateRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserResponse;
import lt.viko.eif.kmakselis.finalproject.user.service.UserService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for user management.
 * Provides CRUD operations on the /api/users endpoint.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Finds a user by ID.
     *
     * @param id the user ID
     * @return the user with HATEOAS links
     */
    @GetMapping("/{id}")
    public EntityModel<UserResponse> getById(@PathVariable("id") Long id) {
        UserResponse user = userService.findById(id);

        return EntityModel.of(
                user,
                linkTo(methodOn(UserController.class).getById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAll()).withRel("users")
        );
    }

    /**
     * Gets all users.
     *
     * @return collection of all users
     */
    @GetMapping
    public CollectionModel<EntityModel<UserResponse>> getAll() {
        List<EntityModel<UserResponse>> users = userService.findAll().stream()
                .map(user -> EntityModel.of(
                        user,
                        linkTo(methodOn(UserController.class).getById(user.id())).withSelfRel(),
                        linkTo(methodOn(UserController.class).getAll()).withRel("users")
                )).toList();
        return CollectionModel.of(
                users,
                linkTo(methodOn(UserController.class).getAll()).withSelfRel()
        );
    }

    /**
     * Registers a new user.
     *
     * @param request the user registration data
     * @return the created user with 201 status
     */
    @PostMapping
    public ResponseEntity<EntityModel<UserResponse>> create(@Valid @RequestBody UserCreateRequest request) {
        UserResponse created = userService.create(request);

        EntityModel<UserResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(UserController.class).getById(created.id())).withSelfRel(),
                linkTo(methodOn(UserController.class).getAll()).withRel("users")
        );

        return ResponseEntity
                .created(linkTo(methodOn(UserController.class).getById(created.id())).toUri())
                .body(model);
    }

    /**
     * Updates user data.
     *
     * @param id the user ID
     * @param request the updated user data
     * @return the updated user
     */
    @PutMapping("/{id}")
    public EntityModel<UserResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody UserCreateRequest request
    ) {
        UserResponse updated = userService.update(id, request);

        return EntityModel.of(
                updated,
                linkTo(methodOn(UserController.class).getById(updated.id())).withSelfRel(),
                linkTo(methodOn(UserController.class).getAll()).withRel("users")
        );
    }

    /**
     * Deletes a user by ID.
     *
     * @param id the user ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        userService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
