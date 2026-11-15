package lt.viko.eif.kmakselis.finalproject.game.repository;

import lt.viko.eif.kmakselis.finalproject.game.entity.GameDiscount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameDiscountRepository extends JpaRepository<GameDiscount, Long> {
    List<GameDiscount> findByGame_GameId(Long gameId);
}
