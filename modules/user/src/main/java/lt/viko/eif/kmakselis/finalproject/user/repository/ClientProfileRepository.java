package lt.viko.eif.kmakselis.finalproject.user.repository;

import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientProfileRepository extends JpaRepository<ClientProfile, Long> {
    Optional<ClientProfile> findByUserId(Long userId);
    Optional<ClientProfile> findByUsername(String username);
}