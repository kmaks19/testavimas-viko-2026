package lt.viko.eif.kmakselis.finalproject.user.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserCreateRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserResponse;
import lt.viko.eif.kmakselis.finalproject.user.entity.User;
import lt.viko.eif.kmakselis.finalproject.user.entity.UserRole;
import lt.viko.eif.kmakselis.finalproject.user.mapper.UserMapper;
import lt.viko.eif.kmakselis.finalproject.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link UserService}.
 * Uses UserRepository for database access and UserMapper for DTO conversion.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found by id: " + id));
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found by email: " + email));
        return userMapper.toResponse(user);
    }

    @Override
    public List<UserResponse> findAll() {
        return userMapper.toResponseList(userRepository.findAll());
    }

    @Override
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Email already exists: " + request.email());
        }
        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(request.password());
        user.setRole(UserRole.valueOf(request.role()));
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse update(Long id, UserCreateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setEmail(request.email());
        user.setRole(UserRole.valueOf(request.role()));
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}
