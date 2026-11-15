package lt.viko.eif.kmakselis.finalproject.game.repository;

import lt.viko.eif.kmakselis.finalproject.game.entity.DlcDiscount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DlcDiscountRepository extends JpaRepository<DlcDiscount, Long> {
    List<DlcDiscount> findByDlc_DlcId(Long dlcId);
}
