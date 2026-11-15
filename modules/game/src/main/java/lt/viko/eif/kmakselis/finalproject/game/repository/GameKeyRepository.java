package lt.viko.eif.kmakselis.finalproject.game.repository;

import lt.viko.eif.kmakselis.finalproject.game.entity.GameKey;
import lt.viko.eif.kmakselis.finalproject.game.entity.KeyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameKeyRepository extends JpaRepository<GameKey, Long> {
    List<GameKey> findByGame_GameIdAndStatus(Long gameId, KeyStatus status);
}
