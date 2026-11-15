package lt.viko.eif.kmakselis.finalproject.game.repository;

import lt.viko.eif.kmakselis.finalproject.game.entity.DlcKey;
import lt.viko.eif.kmakselis.finalproject.game.entity.KeyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DlcKeyRepository extends JpaRepository<DlcKey, Long> {
    List<DlcKey> findByDlc_DlcIdAndStatus(Long dlcId, KeyStatus status);
}
