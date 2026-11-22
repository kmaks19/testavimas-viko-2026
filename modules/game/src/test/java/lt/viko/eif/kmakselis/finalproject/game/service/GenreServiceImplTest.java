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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
}
