package lt.viko.eif.kmakselis.finalproject.game.repository;

import lt.viko.eif.kmakselis.finalproject.game.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findByName(String name);
}
