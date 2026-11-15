package lt.viko.eif.kmakselis.finalproject.game.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import lt.viko.eif.kmakselis.finalproject.game.entity.Review;
import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.GameRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.ReviewRepository;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.user.repository.ClientProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link ReviewService}.
 * Handles review logic using ReviewRepository, GameRepository, and ClientProfileRepository.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final GameRepository gameRepository;
    private final ClientProfileRepository clientProfileRepository;
    private final GameMapper gameMapper;

    @Override
    public ReviewResponse findById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found by id: " + id));
        return gameMapper.toResponse(review);
    }

    @Override
    public List<ReviewResponse> findByGameId(Long gameId) {
        return gameMapper.toReviewResponseList(reviewRepository.findByGame_GameId(gameId));
    }

    @Override
    public ReviewResponse create(Long clientId, ReviewRequest request) {
        ClientProfile client = clientProfileRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client with id " + clientId + " not found"));
        Game game = gameRepository.findById(request.gameId())
                .orElseThrow(() -> new RuntimeException("Game with id " + request.gameId() + " not found"));
        Review review = new Review();
        review.setGame(game);
        review.setClient(client);
        review.setRating(request.rating());
        review.setComment(request.comment());
        return gameMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    public ReviewResponse update(Long id, ReviewRequest request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found by id: " + id));
        review.setRating(request.rating());
        review.setComment(request.comment());
        return gameMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    public void delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new RuntimeException("Review with id " + id + " not found");
        }
        reviewRepository.deleteById(id);
    }
}
