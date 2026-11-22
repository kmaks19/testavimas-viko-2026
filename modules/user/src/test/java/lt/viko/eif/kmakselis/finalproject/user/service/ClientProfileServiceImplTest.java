package lt.viko.eif.kmakselis.finalproject.user.service;

import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileResponse;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.user.entity.User;
import lt.viko.eif.kmakselis.finalproject.user.mapper.UserMapper;
import lt.viko.eif.kmakselis.finalproject.user.repository.ClientProfileRepository;
import lt.viko.eif.kmakselis.finalproject.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientProfileServiceImplTest {
    @Mock
    private ClientProfileRepository clientProfileRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ClientProfileServiceImpl clientProfileService;

    /* Happy Path. Profile is created to an existing user */
    @Test
    void create_shouldSaveProfileLinkedToUser() {
        Long userId = 1L;

        User user = new User();
        user.setId(userId);

        ClientProfileRequest request = new ClientProfileRequest(
                "Vardas",
                "Pavardenis",
                LocalDate.of(2000, 5, 10),
                "Lithuania",
                "Kauno g. 11",
                "+37061111111",
                "vardenis",
                null
        );

        ClientProfileResponse expected = new ClientProfileResponse(
                5L, userId, "Vardas", "Pavardenis",
                LocalDate.of(2000, 5, 10), "Lithuania",
                "+37061111111", "vardenis", null, null
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(clientProfileRepository.save(any(ClientProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userMapper.toResponse(any(ClientProfile.class))).thenReturn(expected);

        ClientProfileResponse result = clientProfileService.create(userId, request);

        assertEquals(expected, result);

        ArgumentCaptor<ClientProfile> captor = ArgumentCaptor.forClass(ClientProfile.class);
        verify(clientProfileRepository).save(captor.capture());

        ClientProfile savedProfile = captor.getValue();

        assertSame(user, savedProfile.getUser());
        assertEquals("Vardas", savedProfile.getFirstName());
        assertEquals("Pavardenis", savedProfile.getLastName());
        assertEquals("Lithuania", savedProfile.getCountry());
        assertEquals(LocalDate.of(2000, 5, 10), savedProfile.getBirthDate());
    }

    /* Negative Test. User does not exist */
    @Test
    void create_shouldThrowWhenUserNotFound() {
        Long userId = 999L;

        ClientProfileRequest request = new ClientProfileRequest(
                "Vardenis", "Pavardenis", LocalDate.of(2000, 5, 10),
                "Lithuania", "Kauno g. 11", null, null, null
        );

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> clientProfileService.create(userId, request)
        );

        assertEquals("User not found by user id: 999", exception.getMessage());

        verify(userRepository).findById(userId);
        verifyNoInteractions(clientProfileRepository, userMapper);
    }

    /* Happy Path (Unit). Existing profile is returned */
    @Test
    void findById_shouldReturnProfile() {
        Long profileId = 5L;

        ClientProfile profile = new ClientProfile();
        profile.setClientId(profileId);

        ClientProfileResponse expected = new ClientProfileResponse(
                profileId, 1L, "Vardas", "Pavarde",
                LocalDate.of(2000, 5, 10), "Lithuania",
                null, "vardenis", null, null
        );

        when(clientProfileRepository.findById(profileId))
                .thenReturn(Optional.of(profile));
        when(userMapper.toResponse(profile)).thenReturn(expected);

        ClientProfileResponse result = clientProfileService.findById(profileId);

        assertEquals(expected, result);

        verify(clientProfileRepository).findById(profileId);
        verify(userMapper).toResponse(profile);
    }

    /* Edge Test (Unit). There are no client profiles */
    @Test
    void findAll_shouldReturnEmptyList() {
        when(clientProfileRepository.findAll()).thenReturn(List.of());
        when(userMapper.toClientResponseList(List.of())).thenReturn(List.of());

        List<ClientProfileResponse> result = clientProfileService.findAll();

        assertTrue(result.isEmpty());

        verify(clientProfileRepository).findAll();
        verify(userMapper).toClientResponseList(List.of());
    }

}
