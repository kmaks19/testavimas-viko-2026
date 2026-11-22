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

import java.util.Optional;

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

    /* Happy Path (Unit). Publisher data is updated */
    @Test
    void update_shouldChangePublisherData() {
        Long publisherId = 1L;

        Publisher existingPublisher = new Publisher();
        existingPublisher.setPublisherId(publisherId);
        existingPublisher.setName("Senas leidejas");
        existingPublisher.setCountry("Latvija");

        PublisherRequest request = new PublisherRequest(
                "Naujas leidejas", "Lietuva", "naujas@gmail.com",
                "+37061111111", "https://naujasleidejas.lt"
        );

        when(publisherRepository.findById(publisherId)).thenReturn(Optional.of(existingPublisher));
        when(publisherRepository.save(existingPublisher)).thenReturn(existingPublisher);

        publisherService.update(publisherId, request);

        assertEquals("Naujas leidejas", existingPublisher.getName());
        assertEquals("Lietuva", existingPublisher.getCountry());
        assertEquals("https://naujasleidejas.lt", existingPublisher.getWebsite());

        verify(publisherRepository).save(existingPublisher);
        verify(gameMapper).toResponse(existingPublisher);
    }

    /* Negative Test (Unit). Publisher does not exist */
    @Test
    void findById_shouldThrowWhenPublisherNotFound() {
        Long publisherId = 999L;

        when(publisherRepository.findById(publisherId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> publisherService.findById(publisherId)
        );

        assertEquals("Publisher with id 999 not found", exception.getMessage());

        verifyNoInteractions(gameMapper);
    }
}
