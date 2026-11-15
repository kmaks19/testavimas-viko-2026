package lt.viko.eif.kmakselis.finalproject.game.repository;

import lt.viko.eif.kmakselis.finalproject.game.entity.Dlc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DlcRepository extends JpaRepository<Dlc, Long> {
    List<Dlc> findByGame_GameId(Long gameId);
}
