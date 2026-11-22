package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import lt.viko.eif.kmakselis.finalproject.game.entity.Review;
import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.GameRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.ReviewRepository;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.user.repository.ClientProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private GameRepository gameRepository;

    @Mock
    private ClientProfileRepository clientProfileRepository;

    @Mock
    private GameMapper gameMapper;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    /* Happy Path. Review is created by an existing client for an existing game */
    @Test
    void create_shoulddSaveReviewLinkedToClientAndGame() {

        Long clientId = 1L;
        Long gameId = 5L;

        ClientProfile client = new ClientProfile();
        client.setClientId(clientId);

        Game game = new Game();
        game.setGameId(gameId);
        game.setTitle("The Witcher 3");

        ReviewRequest request = new ReviewRequest(gameId, 5, "Great game");

        ReviewResponse expected = new ReviewResponse(
                20L, clientId, "user123", gameId,
                "The Witcher 3", 5, "Great game", null
        );

        when(clientProfileRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(gameMapper.toResponse(any(Review.class))).thenReturn(expected);

        ReviewResponse result = reviewService.create(clientId, request);

        assertEquals(expected, result);

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(captor.capture());

        Review savedReview = captor.getValue();

        assertSame(client, savedReview.getClient());
        assertSame(game, savedReview.getGame());
        assertEquals(5, savedReview.getRating());
        assertEquals("Great game", savedReview.getComment());
    }

    /* Negative Test. Client exists, but game doesn't */
    @Test
    void create_shouldThrowWhenGameNotFound() {

        Long clientId = 1L;
        Long gameId = 999L;

        ReviewRequest request = new ReviewRequest(gameId, 4, "Good");

        when(clientProfileRepository.findById(clientId)).thenReturn(Optional.of(new ClientProfile()));
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> reviewService.create(clientId, request)
        );

        assertEquals("Game with id 999 not found", exception.getMessage());

        verify(reviewRepository, never()).save(any(Review.class));
        verifyNoInteractions(gameMapper);
    }

    /* Happy Path. Rating and comment are updated, game and client stay the same */
    @Test
    void update_shouldChangeRatingAndComment() {

        Long reviewId = 26L;

        ClientProfile client = new ClientProfile();
        Game game = new Game();

        Review existingReview = new Review();
        existingReview.setReviewId(reviewId);
        existingReview.setClient(client);
        existingReview.setGame(game);
        existingReview.setRating(2);
        existingReview.setComment("Not good");

        ReviewRequest request = new ReviewRequest(999L, 4, "Pretty good game");

        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
        when(reviewRepository.save(existingReview)).thenReturn(existingReview);

        reviewService.update(reviewId, request);

        assertEquals(4, existingReview.getRating());
        assertEquals("Pretty good game", existingReview.getComment());
        assertSame(client, existingReview.getClient());
        assertSame(game, existingReview.getGame());

        verify(reviewRepository).save(existingReview);
        verifyNoInteractions(gameRepository, clientProfileRepository);
    }

    /* Edge Test (Unit). Game has no reviews */
    @Test
    void findByGameId_shouldReturnEmptyList() {
        Long gameId = 5L;

        when(reviewRepository.findByGame_GameId(gameId)).thenReturn(List.of());
        when(gameMapper.toReviewResponseList(List.of())).thenReturn(List.of());

        List<ReviewResponse> result = reviewService.findByGameId(gameId);

        assertTrue(result.isEmpty());

        verify(reviewRepository).findByGame_GameId(gameId);
    }

}
