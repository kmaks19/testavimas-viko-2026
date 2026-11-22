package lt.viko.eif.kmakselis.finalproject.game.service;

import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.Publisher;
import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.PublisherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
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

    /* Happy Path (Unit). New publisher is created */
    @Test
    void create_shouldSavePublisher() {
        PublisherRequest request = new PublisherRequest(
                "Testinis leidejas", "Lenkija", "leidejas@gmail.com",
                "+48600000000", "https://leidejas.pl"
        );

        PublisherResponse expected = new PublisherResponse(
                1L, "Testinis leidejas", "Lenkija", "leidejas@gmail.com",
                "+48600000000", "https://leidejas.pl"
        );

        when(publisherRepository.save(any(Publisher.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(gameMapper.toResponse(any(Publisher.class))).thenReturn(expected);

        PublisherResponse result = publisherService.create(request);

        assertEquals(expected, result);

        ArgumentCaptor<Publisher> captor = ArgumentCaptor.forClass(Publisher.class);
        verify(publisherRepository).save(captor.capture());

        Publisher savedPublisher = captor.getValue();

        assertEquals("Testinis leidejas", savedPublisher.getName());
        assertEquals("Lenkija", savedPublisher.getCountry());
        assertEquals("leidejas@gmail.com", savedPublisher.getEmail());
    }

    /* Edge Test (Unit). There are no publishers */
    @Test
    void findAll_shouldReturnEmptyList() {
        when(publisherRepository.findAll()).thenReturn(List.of());
        when(gameMapper.toPublisherResponseList(List.of())).thenReturn(List.of());

        List<PublisherResponse> result = publisherService.findAll();

        assertTrue(result.isEmpty());

        verify(publisherRepository).findAll();
    }
}
