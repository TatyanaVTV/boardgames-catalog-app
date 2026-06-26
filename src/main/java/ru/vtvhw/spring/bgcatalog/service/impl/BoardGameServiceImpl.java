package ru.vtvhw.spring.bgcatalog.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.vtvhw.spring.bgcatalog.domain.BoardGame;
import ru.vtvhw.spring.bgcatalog.domain.Genre;
import ru.vtvhw.spring.bgcatalog.repository.BoardGameRepository;
import ru.vtvhw.spring.bgcatalog.service.BoardGameService;
import ru.vtvhw.spring.bgcatalog.service.PublisherService;

import java.util.List;
import java.util.UUID;

import static java.time.LocalDateTime.now;
import static ru.vtvhw.spring.bgcatalog.exception.NotFoundException.boardGameNotFound;

@Service
@RequiredArgsConstructor
@Slf4j
public class BoardGameServiceImpl implements BoardGameService {
    private final BoardGameRepository boardGameRepository;
    private final PublisherService publisherService;

    @Override
    public List<BoardGame> findAllActive() {
        return boardGameRepository.findAllByDeletedFalseAndPublisherDeletedFalseOrderByCreatedDateAsc();
    }

    @Override
    public List<BoardGame> findAll() {
        return boardGameRepository.findAllByOrderByCreatedDateAsc();
    }

    @Override
    public BoardGame getById(UUID id) {
        log.info("[BoardGameService] Get board game by ID: {}", id);
        return boardGameRepository.findById(id)
                .orElseThrow(() -> boardGameNotFound(id));
    }

    @Override
    public BoardGame create(String name, int minPlayers, int maxPlayers, int ageRecommendation,
                            Genre genre, UUID publisherId) {
        log.info("""
                [BoardGameService] Create board game:
                    name={}, minPlayers={}, maxPlayers={}, ageRecommendation={}, genre={}, publisherId={}
                """,
                name, minPlayers, maxPlayers, ageRecommendation, genre, publisherId);
        var publisher = publisherService.getById(publisherId);
        var game = BoardGame.builder()
                .name(name)
                .minPlayers(minPlayers)
                .maxPlayers(maxPlayers)
                .ageRecommendation(ageRecommendation)
                .genre(genre)
                .publisher(publisher)
                .build();
        return boardGameRepository.save(game);
    }

    @Override
    public void delete(UUID id) {
        log.info("[BoardGameService] Delete board game by ID: {}", id);
        var game = getById(id);
        game.setDeleted(true);
        game.setDeletedDate(now());
        boardGameRepository.save(game);
    }

    @Override
    public void restore(UUID id) {
        log.info("[BoardGameService] Restore board game by ID: {}", id);
        var game = boardGameRepository.findById(id)
                .orElseThrow(() -> boardGameNotFound(id));
        game.setDeleted(false);
        game.setDeletedDate(null);
        boardGameRepository.save(game);
    }
}
