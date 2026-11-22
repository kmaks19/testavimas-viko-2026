package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.dto.GameCreateRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.AgeRating;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import lt.viko.eif.kmakselis.finalproject.game.entity.Publisher;
import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.GameRepository;
import lt.viko.eif.kmakselis.finalproject.game.repository.PublisherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GameServiceImplTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private PublisherRepository publisherRepository;

    @Mock
    private GameMapper gameMapper;

    @InjectMocks
    private GameServiceImpl gameService;

    /* Happy Path. Game is created for an existing publisher */
    @Test
    void create_shouldSaveGameWithPublisher() {

        Long publisherId = 1L;

        Publisher publisher = new Publisher();
        publisher.setPublisherId(publisherId);
        publisher.setName("CD Projekt RED");

        GameCreateRequest request = new GameCreateRequest(
                "Cyberpunk 2077",
                "Open world RPG",
                new BigDecimal("59.99"),
                LocalDate.of(2020, 12, 10),
                "PEGI_16",
                null,
                publisherId
        );

        GameResponse expected = new GameResponse(
                10L, "Cyberpunk 2077", "Open world RPG",
                new BigDecimal("59.99"), LocalDate.of(2020, 12, 10),
                "PEGI_16", null, "CD Projekt RED", null
        );

        when(publisherRepository.findById(publisherId)).thenReturn(Optional.of(publisher));
        when(gameRepository.save(any(Game.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(gameMapper.toResponse(any(Game.class))).thenReturn(expected);

        GameResponse result = gameService.create(request);

        assertEquals(expected, result);

        ArgumentCaptor<Game> captor = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(captor.capture());

        Game savedGame = captor.getValue();

        assertEquals("Cyberpunk 2077", savedGame.getTitle());
        assertEquals(new BigDecimal("59.99"), savedGame.getPrice());
        assertEquals(AgeRating.PEGI_16, savedGame.getAgeRating());
        assertSame(publisher, savedGame.getPublisher());
    }

    /* Negative Test. Publisher does not exist */
    @Test
    void create_shouldThrowWhenPublisherNotFound() {

        Long publisherId = 999L;

        GameCreateRequest request = new GameCreateRequest(
                "Cyberpunk 2077", "Open world RPG", new BigDecimal("59.99"),
                LocalDate.of(2020, 12, 10), "PEGI_16", null, publisherId
        );

        when(publisherRepository.findById(publisherId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> gameService.create(request)
        );

        assertEquals("Publisher with id 999 not found", exception.getMessage());

        verify(publisherRepository).findById(publisherId);
        verifyNoInteractions(gameRepository, gameMapper);
    }

    /* Negative Test. Age rating value does not exist */
    @Test
    void create_shouldThrowWhenAgeRatingIsInvalid() {

        Long publisherId = 1L;

        GameCreateRequest request = new GameCreateRequest(
                "Cyberpunk 2077", "Open world RPG", new BigDecimal("59.99"),
                LocalDate.of(2020, 12, 10), "PEGI_21", null, publisherId
        );

        when(publisherRepository.findById(publisherId)).thenReturn(Optional.of(new Publisher()));

        assertThrows(
                IllegalArgumentException.class,
                () -> gameService.create(request)
        );

        verify(gameRepository, never()).save(any(Game.class));
        verifyNoInteractions(gameMapper);
    }

    /* Negative Test. Game does not exist */
    @Test
    void findByid_shouldThrowWhenGameNotFound() {

        Long gameId = 999L;

        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> gameService.findByid(gameId)
        );

        assertEquals("Game with id 999 not found", exception.getMessage());

        verify(gameRepository).findById(gameId);
        verifyNoInteractions(gameMapper);
    }

    /* Happy Path. Game data and publisher are updated */
    @Test
    void update_shouldChangeGameDataAndPublisher() {

        Long gameId = 1L;
        Long newPublisherId = 2L;

        Publisher oldPublisher = new Publisher();
        oldPublisher.setPublisherId(1L);

        Publisher newPublisher = new Publisher();
        newPublisher.setPublisherId(newPublisherId);

        Game existingGame = new Game();
        existingGame.setGameId(gameId);
        existingGame.setTitle("Old title");
        existingGame.setPrice(new BigDecimal("10.00"));
        existingGame.setPublisher(oldPublisher);

        GameCreateRequest request = new GameCreateRequest(
                "New title",
                "New description",
                new BigDecimal("19.99"),
                LocalDate.of(2024, 1, 1),
                "PEGI_12",
                "https://example.com/image.png",
                newPublisherId
        );

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(existingGame));
        when(publisherRepository.findById(newPublisherId)).thenReturn(Optional.of(newPublisher));
        when(gameRepository.save(existingGame)).thenReturn(existingGame);

        gameService.update(gameId, request);

        assertEquals("New title", existingGame.getTitle());
        assertEquals(new BigDecimal("19.99"), existingGame.getPrice());
        assertEquals(AgeRating.PEGI_12, existingGame.getAgeRating());
        assertEquals("https://example.com/image.png", existingGame.getImageUrl());
        assertSame(newPublisher, existingGame.getPublisher());

        verify(gameRepository).save(existingGame);
        verify(gameMapper).toResponse(existingGame);
    }

}
