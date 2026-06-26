package ru.vtvhw.spring.bgcatalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vtvhw.spring.bgcatalog.domain.BoardGame;

import java.util.List;
import java.util.UUID;

public interface BoardGameRepository extends JpaRepository<BoardGame, UUID> {
    List<BoardGame> findAllByDeletedFalseAndPublisherDeletedFalseOrderByCreatedDateAsc();
    List<BoardGame> findAllByOrderByCreatedDateAsc();
}
