package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.PublisherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PublisherServiceImplTest {

    @Mock
    private PublisherRepository publisherRepository;

    @Mock
    private GameMapper gameMapper;

    @InjectMocks
    private PublisherServiceImpl publisherService;

    /* Negative Test. Removal of non-existing publisher */
    @Test
    void delete_shouldThrowWhenPublisherNotFound() {

        Long publisherId = 999L;

        when(publisherRepository.existsById(publisherId)).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> publisherService.delete(publisherId)
        );

        assertEquals("Publisher with id 999 not found", exception.getMessage());

        verify(publisherRepository, never()).deleteById(anyLong());
    }

}
