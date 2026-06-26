package ru.vtvhw.spring.bgcatalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vtvhw.spring.bgcatalog.domain.Publisher;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PublisherRepository extends JpaRepository<Publisher, UUID> {
    List<Publisher> findAllByDeletedFalse();
    List<Publisher> findAllByOrderByNameAsc();
    Optional<Publisher> findByName(String name);
}
