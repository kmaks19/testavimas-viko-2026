package lt.viko.eif.kmakselis.finalproject.game.repository;

import lt.viko.eif.kmakselis.finalproject.game.entity.GameGenre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameGenreRepository extends JpaRepository<GameGenre, Long> {
    List<GameGenre> findByGame_GameId(Long gameId);
    List<GameGenre> findByGenre_GenreId(Long genreId);
}
