package ru.vtvhw.spring.bgcatalog.service;

import ru.vtvhw.spring.bgcatalog.domain.BoardGame;
import ru.vtvhw.spring.bgcatalog.domain.Genre;

import java.util.List;
import java.util.UUID;

public interface BoardGameService {
    List<BoardGame> findAllActive();
    List<BoardGame> findAll();
    BoardGame getById(UUID id);
    BoardGame create(String name, int minPlayers, int maxPlayers, int ageRecommendation,
                     Genre genre, UUID publisherId);
    void delete(UUID id);
    void restore(UUID id);
}
