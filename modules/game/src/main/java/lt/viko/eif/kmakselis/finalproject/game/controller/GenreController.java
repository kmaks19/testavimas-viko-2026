package lt.viko.eif.kmakselis.finalproject.game.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.game.dto.GenreRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GenreResponse;
import lt.viko.eif.kmakselis.finalproject.game.service.GenreService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for genre management.
 * Provides endpoints for CRUD operations at /api/genres.
 *
 * @author kmakselis
 */
@RestController
@RequestMapping("/api/genres")
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    /**
     * Finds a genre by its ID.
     *
     * @param id the genre ID
     * @return the genre with HATEOAS links
     */
    @GetMapping("/{id}")
    public EntityModel<GenreResponse> getById(@PathVariable("id") Long id) {
        GenreResponse genre = genreService.findById(id);

        return EntityModel.of(
                genre,
                linkTo(methodOn(GenreController.class).getById(id)).withSelfRel()
        );
    }

    /**
     * Gets all genres.
     *
     * @return collection of all genres
     */
    @GetMapping
    public CollectionModel<EntityModel<GenreResponse>> getAll() {
        List<EntityModel<GenreResponse>> genres = genreService.findAll().stream()
                .map(genre -> EntityModel.of(
                        genre,
                        linkTo(methodOn(GenreController.class).getById(genre.genreId())).withSelfRel(),
                        linkTo(methodOn(GenreController.class).getAll()).withRel("genres")
                )).toList();
        return CollectionModel.of(
                genres,
                linkTo(methodOn(GenreController.class).getAll()).withSelfRel()
        );
    }

    /**
     * Creates a new genre.
     *
     * @param request the genre data
     * @return the created genre with 201 status
     */
    @PostMapping
    public ResponseEntity<EntityModel<GenreResponse>> create(@Valid @RequestBody GenreRequest request) {
        GenreResponse created = genreService.create(request);

        EntityModel<GenreResponse> model = EntityModel.of(
                created,
                linkTo(methodOn(GenreController.class).getById(created.genreId())).withSelfRel(),
                linkTo(methodOn(GenreController.class).getAll()).withRel("genres")
        );

        return ResponseEntity
                .created(linkTo(methodOn(GenreController.class).getById(created.genreId())).toUri())
                .body(model);
    }

    /**
     * Updates a genre by ID.
     *
     * @param id the genre ID
     * @param request the updated genre data
     * @return the updated genre
     */
    @PutMapping("/{id}")
    public EntityModel<GenreResponse> update(@PathVariable("id") Long id, @Valid @RequestBody GenreRequest request) {
        GenreResponse updated = genreService.update(id, request);

        return EntityModel.of(
                updated,
                linkTo(methodOn(GenreController.class).getById(updated.genreId())).withSelfRel(),
                linkTo(methodOn(GenreController.class).getAll()).withRel("genres")
        );
    }

    /**
     * Deletes a genre by ID.
     *
     * @param id the genre ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        genreService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
