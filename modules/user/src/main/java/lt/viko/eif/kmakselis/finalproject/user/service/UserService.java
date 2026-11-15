package lt.viko.eif.kmakselis.finalproject.user.service;

import lt.viko.eif.kmakselis.finalproject.user.dto.UserCreateRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserResponse;

import java.util.List;

/**
 * Service interface for user account operations.
 *
 * @author kmakselis
 */
public interface UserService {

    /**
     * Finds a user by ID.
     *
     * @param id the user ID
     * @return user response DTO
     */
    UserResponse findById(Long id);

    /**
     * Finds a user by email address.
     *
     * @param email the email to search for
     * @return user response DTO
     */
    UserResponse findByEmail(String email);

    /**
     * Returns all users.
     *
     * @return list of all users
     */
    List<UserResponse> findAll();

    /**
     * Creates a new user account.
     *
     * @param request the registration data
     * @return the created user
     */
    UserResponse create(UserCreateRequest request);

    /**
     * Updates a user.
     *
     * @param id the user ID
     * @param request the updated user data
     * @return the updated user
     */
    UserResponse update(Long id, UserCreateRequest request);

    /**
     * Deletes a user by ID.
     *
     * @param id the user ID
     */
    void delete(Long id);
}
