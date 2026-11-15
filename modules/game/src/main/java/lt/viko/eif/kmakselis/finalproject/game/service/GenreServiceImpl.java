package lt.viko.eif.kmakselis.finalproject.game.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.game.dto.GenreRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GenreResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.Genre;
import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link GenreService}.
 * Uses GenreRepository and GameMapper for data access and mapping.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;
    private final GameMapper gameMapper;

    @Override
    public GenreResponse findById(Long id) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Genre with id " + id + " not found"));
        return gameMapper.toResponse(genre);
    }

    @Override
    public List<GenreResponse> findAll() {
        return gameMapper.toGenreResponseList(genreRepository.findAll());
    }

    @Override
    public GenreResponse create(GenreRequest request) {
        Genre genre = new Genre();
        genre.setName(request.name());
        return gameMapper.toResponse(genreRepository.save(genre));
    }

    @Override
    public GenreResponse update(Long id, GenreRequest request) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Genre with id " + id + " not found"));
        genre.setName(request.name());
        return gameMapper.toResponse(genreRepository.save(genre));
    }

    @Override
    public void delete(Long id) {
        if (!genreRepository.existsById(id)) {
            throw new RuntimeException("Genre with id " + id + " not found");
        }
        genreRepository.deleteById(id);
    }
}
