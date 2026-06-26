package ru.vtvhw.spring.bgcatalog.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.vtvhw.spring.bgcatalog.domain.Publisher;
import ru.vtvhw.spring.bgcatalog.repository.PublisherRepository;
import ru.vtvhw.spring.bgcatalog.service.PublisherService;

import java.util.List;
import java.util.UUID;

import static java.time.LocalDateTime.now;
import static ru.vtvhw.spring.bgcatalog.exception.NotFoundException.publisherNotFound;

@Service
@RequiredArgsConstructor
@Slf4j
public class PublisherServiceImpl implements PublisherService {
    private final PublisherRepository publisherRepository;

    @Override
    public List<Publisher> findAllActive() {
        return publisherRepository.findAllByDeletedFalse();
    }

    @Override
    public List<Publisher> findAll() {
        return publisherRepository.findAllByOrderByNameAsc();
    }

    @Override
    public Publisher getById(UUID id) {
        log.info("[PublisherService] Get publisher by ID: {}", id);
        return publisherRepository.findById(id)
                .orElseThrow(() -> publisherNotFound(id));
    }

    @Override
    public Publisher getByName(String name) {
        log.info("[PublisherService] Get publisher by name: {}", name);
        return publisherRepository.findByName(name)
                .orElseThrow(() -> publisherNotFound(name));
    }

    @Override
    public Publisher save(Publisher publisher) {
        log.info("[PublisherService] Save publisher: {}", publisher);
        return publisherRepository.save(publisher);
    }

    @Override
    public void delete(UUID id) {
        log.info("[PublisherService] Delete publisher by ID: {}", id);
        var publisher = getById(id);
        publisher.setDeleted(true);
        publisher.setDeletedDate(now());
        publisherRepository.save(publisher);
    }

    @Override
    public void restore(UUID id) {
        log.info("[PublisherService] Restore publisher by ID: {}", id);
        var publisher = publisherRepository.findById(id)
                .orElseThrow(() -> publisherNotFound(id));
        publisher.setDeleted(false);
        publisher.setDeletedDate(null);
        publisherRepository.save(publisher);
    }
}
