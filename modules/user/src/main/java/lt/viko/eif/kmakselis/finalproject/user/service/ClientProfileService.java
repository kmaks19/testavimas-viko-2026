package lt.viko.eif.kmakselis.finalproject.user.service;

import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileResponse;

import java.util.List;

/**
 * Service interface for client profile management.
 *
 * @author kmakselis
 */
public interface ClientProfileService {

    /**
     * Finds a client profile by ID.
     *
     * @param id the profile ID
     * @return client profile DTO
     */
    ClientProfileResponse findById(Long id);

    /**
     * Finds a client profile by user ID.
     *
     * @param userId the user ID linked to the profile
     * @return client profile DTO
     */
    ClientProfileResponse findByUserId(Long userId);

    /**
     * Gets all client profiles.
     *
     * @return list of all profiles
     */
    List<ClientProfileResponse> findAll();

    /**
     * Creates a new client profile for a user.
     *
     * @param userId the user to create the profile for
     * @param request the profile data
     * @return the created profile
     */
    ClientProfileResponse create(Long userId, ClientProfileRequest request);

    /**
     * Updates a client profile.
     *
     * @param id the profile ID
     * @param request the updated profile data
     * @return the updated profile
     */
    ClientProfileResponse update(Long id, ClientProfileRequest request);

    /**
     * Deletes a client profile by ID.
     *
     * @param id the profile ID
     */
    void delete(Long id);
}
