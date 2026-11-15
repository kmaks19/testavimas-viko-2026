package lt.viko.eif.kmakselis.finalproject.game.service;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.Publisher;
import lt.viko.eif.kmakselis.finalproject.game.mapper.GameMapper;
import lt.viko.eif.kmakselis.finalproject.game.repository.PublisherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link PublisherService}.
 * Uses PublisherRepository for database operations and GameMapper for mapping.
 *
 * @author kmakselis
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PublisherServiceImpl implements PublisherService {

    private final PublisherRepository publisherRepository;
    private final GameMapper gameMapper;

    @Override
    public PublisherResponse findById(Long id) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publisher with id " + id + " not found"));
        return gameMapper.toResponse(publisher);
    }

    @Override
    public List<PublisherResponse> findAll() {
        return gameMapper.toPublisherResponseList(publisherRepository.findAll());
    }

    @Override
    public PublisherResponse create(PublisherRequest request) {
        Publisher publisher = new Publisher();
        publisher.setName(request.name());
        publisher.setCountry(request.country());
        publisher.setEmail(request.email());
        publisher.setPhoneNumber(request.phoneNumber());
        publisher.setWebsite(request.website());
        return gameMapper.toResponse(publisherRepository.save(publisher));
    }

    @Override
    public PublisherResponse update(Long id, PublisherRequest request) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publisher with id " + id + " not found"));
        publisher.setName(request.name());
        publisher.setCountry(request.country());
        publisher.setEmail(request.email());
        publisher.setPhoneNumber(request.phoneNumber());
        publisher.setWebsite(request.website());
        return gameMapper.toResponse(publisherRepository.save(publisher));

    }

    @Override
    public void delete(Long id) {
        if (!publisherRepository.existsById(id)) {
            throw new RuntimeException("Publisher with id " + id + " not found");
        }
        publisherRepository.deleteById(id);
    }
}
