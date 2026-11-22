package lt.viko.eif.kmakselis.finalproject.user.service;

import lt.viko.eif.kmakselis.finalproject.user.dto.UserCreateRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserResponse;
import lt.viko.eif.kmakselis.finalproject.user.entity.User;
import lt.viko.eif.kmakselis.finalproject.user.entity.UserRole;
import lt.viko.eif.kmakselis.finalproject.user.mapper.UserMapper;
import lt.viko.eif.kmakselis.finalproject.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    /* Happy Path. User exists */
    @Test
    void findById_shouldReturnUser() {
        Long userId = 1L;

        User user = new User();
        user.setId(userId);
        user.setEmail("testing@gmail.com");

        UserResponse expected = new UserResponse(
                userId, "testing@gmail.com", "client",
                true, false, null, null
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(expected);

        UserResponse result = userService.findById(userId);

        assertEquals(expected, result);
        assertEquals("testing@gmail.com", result.email());

        verify(userRepository).findById(userId);
        verify(userMapper).toResponse(user);
    }

    /* Negative Test. User does not exist */
    @Test
    void findById_shouldThrowWhenUserNotFound() {

        Long userId = 999L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.findById(userId)
        );

        assertEquals("User not found by id: 999", exception.getMessage());

        verify(userRepository).findById(userId);
        verifyNoInteractions(userMapper);
    }

    /* Negative Test. Email not found */
    @Test
    void findByEmail_shouldThrowWhenEmailNotFound() {
        String email = "none@gmail.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.findByEmail(email)
        );

        assertEquals("User not found by email: none@gmail.com", exception.getMessage());

        verify(userRepository).findByEmail(email);
        verifyNoInteractions(userMapper);
    }

    /* Happy Path. New User Creation */
    @Test
    void create_shouldSaveNewUser() {
        UserCreateRequest request = new UserCreateRequest(
                "new@gmail.com", "password123", "client"
        );

        UserResponse expected = new UserResponse(
                10L, "new@gmail.com", "client",
                true, false, null, null
        );

        when(userRepository.existsByEmail("new@gmail.com")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userMapper.toResponse(any(User.class))).thenReturn(expected);

        UserResponse result = userService.create(request);

        assertEquals(expected, result);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("new@gmail.com", savedUser.getEmail());
        assertEquals("password123", savedUser.getPasswordHash());
        assertEquals(UserRole.client, savedUser.getRole());
    }

    /* Negative Test. Email already exists */
    @Test
    void create_shouldThrowWhenEmailAlreadyExists() {
        UserCreateRequest request = new UserCreateRequest(
                "user@gmail.com", "psw123", "client"
        );

        when(userRepository.existsByEmail("user@gmail.com")).thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.create(request)
        );

        assertEquals("Email already exists: user@gmail.com", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userMapper);
    }

    /* Negative Test. Role is written in uppercase letters */
    @Test
    void create_shouldThrowWhenRoleIsInvalid() {
        UserCreateRequest request = new UserCreateRequest(
                "new@gmail.com", "psw123", "ADMIN"
        );

        when(userRepository.existsByEmail("new@gmail.com")).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.create(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userMapper);
    }

    /* Happy Path. User update (password should not change) */
    @Test
    void update_shouldChangeEmailAndRole() {
        Long userId = 1L;

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setEmail("old@gmail.com");
        existingUser.setPasswordHash("oldhash");
        existingUser.setRole(UserRole.client);

        UserCreateRequest request = new UserCreateRequest(
                "new@gmail.com", "otherpsw123", "admin"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        userService.update(userId, request);

        assertEquals("new@gmail.com", existingUser.getEmail());
        assertEquals(UserRole.admin, existingUser.getRole());
        assertEquals("oldhash", existingUser.getPasswordHash());

        verify(userRepository).save(existingUser);
        verify(userMapper).toResponse(existingUser);
    }

    /* Negative Test. Removal of unexisting user */
    @Test
    void delete_shouldThrowWhenUserNotFound() {
        Long userId = 999L;

        when(userRepository.existsById(userId)).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.delete(userId)
        );

        assertEquals("User not found with id: 999", exception.getMessage());

        verify(userRepository, never()).deleteById(anyLong());
    }

}
