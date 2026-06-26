package ru.vtvhw.spring.bgcatalog.service;

import ru.vtvhw.spring.bgcatalog.domain.Publisher;

import java.util.List;
import java.util.UUID;

public interface PublisherService {
    List<Publisher> findAllActive();
    List<Publisher> findAll();
    Publisher getById(UUID id);
    Publisher getByName(String name);
    Publisher save(Publisher publisher);
    void delete(UUID id);
    void restore(UUID id);
}
