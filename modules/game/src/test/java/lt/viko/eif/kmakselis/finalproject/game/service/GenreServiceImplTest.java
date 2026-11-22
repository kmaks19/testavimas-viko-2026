package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.dto.GenreRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GenreResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.Genre;
import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.GenreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GenreServiceImplTest {

    @Mock
    private GenreRepository genreRepository;

    @Mock
    private GameMapper gameMapper;

    @InjectMocks
    private GenreServiceImpl genreService;

    /* Happy Path. New genre is created */
    @Test
    void create_shouldSaveGenreWithName() {

        GenreRequest request = new GenreRequest("Strategy");
        GenreResponse expected = new GenreResponse(3L, "Strategy");

        when(genreRepository.save(any(Genre.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(gameMapper.toResponse(any(Genre.class))).thenReturn(expected);

        GenreResponse result = genreService.create(request);

        assertEquals(expected, result);

        ArgumentCaptor<Genre> captor = ArgumentCaptor.forClass(Genre.class);
        verify(genreRepository).save(captor.capture());

        assertEquals("Strategy", captor.getValue().getName());
    }

    /* Happy Path (Unit). Genre is renamed */
    @Test
    void update_shouldChangeGenreName() {
        Long genreId = 3L;

        Genre existingGenre = new Genre();
        existingGenre.setGenreId(genreId);
        existingGenre.setName("Strategija");

        GenreRequest request = new GenreRequest("Taktika");

        when(genreRepository.findById(genreId)).thenReturn(Optional.of(existingGenre));
        when(genreRepository.save(existingGenre)).thenReturn(existingGenre);

        genreService.update(genreId, request);

        assertEquals("Taktika", existingGenre.getName());

        verify(genreRepository).save(existingGenre);
        verify(gameMapper).toResponse(existingGenre);
    }

    /* Negative Test (Unit). Genre does not exist */
    @Test
    void findById_shouldThrowWhenGenreNotFound() {
        Long genreId = 999L;

        when(genreRepository.findById(genreId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> genreService.findById(genreId)
        );

        assertEquals("Genre with id 999 not found", exception.getMessage());

        verifyNoInteractions(gameMapper);
    }
}
