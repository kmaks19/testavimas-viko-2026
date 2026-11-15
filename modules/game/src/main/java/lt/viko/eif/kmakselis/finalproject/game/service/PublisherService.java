package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherResponse;

import java.util.List;

/**
 * Service interface for publisher-related operations.
 *
 * @author kmakselis
 */
public interface PublisherService {

    /**
     * Finds a publisher by ID.
     *
     * @param id the publisher ID
     * @return publisher response DTO
     */
    PublisherResponse findById(Long id);

    /**
     * Gets all publishers.
     *
     * @return list of all publishers
     */
    List<PublisherResponse> findAll();

    /**
     * Creates a new publisher.
     *
     * @param request the publisher data
     * @return the created publisher
     */
    PublisherResponse create(PublisherRequest request);

    /**
     * Updates a publisher.
     *
     * @param id the publisher ID
     * @param request the updated data
     * @return the updated publisher
     */
    PublisherResponse update(Long id, PublisherRequest request);

    /**
     * Deletes a publisher by ID.
     *
     * @param id the publisher ID
     */
    void delete(Long id);
}
