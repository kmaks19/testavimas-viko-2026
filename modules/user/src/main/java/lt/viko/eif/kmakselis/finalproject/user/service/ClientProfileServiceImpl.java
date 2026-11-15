package lt.viko.eif.kmakselis.finalproject.user.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileResponse;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.user.entity.User;
import lt.viko.eif.kmakselis.finalproject.user.mapper.UserMapper;
import lt.viko.eif.kmakselis.finalproject.user.repository.ClientProfileRepository;
import lt.viko.eif.kmakselis.finalproject.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link ClientProfileService}.
 * Manages client profiles using ClientProfileRepository and UserMapper.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ClientProfileServiceImpl implements ClientProfileService {

    private final ClientProfileRepository clientProfileRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public ClientProfileResponse findById(Long id) {
        ClientProfile profile = clientProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client profile not found by id: " + id));
        return userMapper.toResponse(profile);
    }

    @Override
    public ClientProfileResponse findByUserId(Long userId) {
        ClientProfile profile = clientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Client profile not found by user id: " + userId));
        return userMapper.toResponse(profile);
    }

    @Override
    public List<ClientProfileResponse> findAll() {
        return userMapper.toClientResponseList(clientProfileRepository.findAll());
    }

    @Override
    public ClientProfileResponse create(Long userId, ClientProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found by user id: " + userId));
        ClientProfile profile = new ClientProfile();
        profile.setUser(user);
        profile.setFirstName(request.firstName());
        profile.setLastName(request.lastName());
        profile.setBirthDate(request.birthDate());
        profile.setCountry(request.country());
        profile.setAddress(request.address());
        profile.setPhoneNumber(request.phoneNumber());
        profile.setUsername(request.username());
        profile.setProfilePicture(request.profilePicture());
        return userMapper.toResponse(clientProfileRepository.save(profile));
    }

    @Override
    public ClientProfileResponse update(Long id, ClientProfileRequest request) {
        ClientProfile profile = clientProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client profile not found by id: " + id));
        profile.setFirstName(request.firstName());
        profile.setLastName(request.lastName());
        profile.setBirthDate(request.birthDate());
        profile.setCountry(request.country());
        profile.setAddress(request.address());
        profile.setPhoneNumber(request.phoneNumber());
        profile.setUsername(request.username());
        profile.setProfilePicture(request.profilePicture());
        return userMapper.toResponse(clientProfileRepository.save(profile));
    }

    @Override
    public void delete(Long id) {
        if (!clientProfileRepository.existsById(id)) {
            throw new RuntimeException("Client profile not found by id: " + id);
        }
        clientProfileRepository.deleteById(id);
    }
}
