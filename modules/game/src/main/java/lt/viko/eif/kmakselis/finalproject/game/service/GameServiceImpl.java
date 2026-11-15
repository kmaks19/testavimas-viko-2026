package lt.viko.eif.kmakselis.finalproject.game.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameCreateRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.AgeRating;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import lt.viko.eif.kmakselis.finalproject.game.entity.Publisher;
import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.GameRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.PublisherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link GameService}.
 * Uses GameRepository for database access and GameMapper for DTO conversion.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final PublisherRepository publisherRepository;
    private final GameMapper gameMapper;

    @Override
    public GameResponse findByid(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Game with id " + id + " not found"));
        return gameMapper.toResponse(game);
    }

    @Override
    public List<GameResponse> findAll() {
        return gameMapper.toResponseList(gameRepository.findAll());
    }

    @Override
    public GameResponse create(GameCreateRequest request) {
        Publisher publisher = publisherRepository.findById(request.publisherId())
                .orElseThrow(() -> new RuntimeException("Publisher with id " + request.publisherId() + " not found"));
        Game game = new Game();
        game.setTitle(request.title());
        game.setDescription(request.description());
        game.setPrice(request.price());
        game.setReleaseDate(request.releaseDate());
        game.setAgeRating(AgeRating.valueOf(request.ageRating()));
        game.setPublisher(publisher);
        return gameMapper.toResponse(gameRepository.save(game));
    }

    @Override
    public GameResponse update(Long id, GameCreateRequest request) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Game not found by id: " + id));
        Publisher publisher = publisherRepository.findById(request.publisherId())
                .orElseThrow(() -> new RuntimeException("Publisher with id " + request.publisherId() + " not found"));
        game.setTitle(request.title());
        game.setDescription(request.description());
        game.setPrice(request.price());
        game.setReleaseDate(request.releaseDate());
        game.setAgeRating(AgeRating.valueOf(request.ageRating()));
        game.setImageUrl(request.imageUrl());
        game.setPublisher(publisher);
        return gameMapper.toResponse(gameRepository.save(game));
    }

    @Override
    public void delete(Long id) {
        if (!gameRepository.existsById(id)) {
            throw new RuntimeException("Game with id " + id + " not found");
        }
        gameRepository.deleteById(id);
    }
}
