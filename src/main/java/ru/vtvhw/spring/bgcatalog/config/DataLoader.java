package ru.vtvhw.spring.bgcatalog.config;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.vtvhw.spring.bgcatalog.domain.Publisher;
import ru.vtvhw.spring.bgcatalog.service.BoardGameService;
import ru.vtvhw.spring.bgcatalog.service.PublisherService;

import static ru.vtvhw.spring.bgcatalog.domain.Genre.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final PublisherService publisherService;
    private final BoardGameService boardGameService;

    private static final Publisher CROWD_GAMES = Publisher.builder()
            .name("Crowd Games")
            .website("https://www.crowdgames.ru/")
            .build();

    private static final Publisher GAGA = Publisher.builder()
            .name("GaGa Games")
            .website("https://gaga-games.com")
            .build();

    private static final Publisher COSMODROME_GAMES = Publisher.builder()
            .name("Cosmodrome Games")
            .website("https://cosmodromegames.com")
            .build();

    @Override
    @Transactional
    public void run(String... args) {
        initPublishers();
        initBoardGames();
    }

    @Transactional
    private void initPublishers() {
        if (!publisherService.findAllActive().isEmpty()) return;

        log.info("[DataLoader] Creating publishers...");
        publisherService.save(CROWD_GAMES);
        publisherService.save(GAGA);
        publisherService.save(COSMODROME_GAMES);
        log.info("[DataLoader] Publishers have been created");
    }

    @Transactional
    private void initBoardGames() {
        if (!boardGameService.findAllActive().isEmpty()) return;

        var crowd = publisherService.getByName(CROWD_GAMES.getName()).getId();
        var gaga = publisherService.getByName(GAGA.getName()).getId();
        var cosmo = publisherService.getByName(COSMODROME_GAMES.getName()).getId();

        log.info("[DataLoader] Creating board games...");
        // Евро
        boardGameService.create("Нусфьорд",  1, 4, 12, EURO, crowd);
        boardGameService.create("Фейя. Болотный край", 2, 4, 14, EURO, crowd);
        boardGameService.create("Галактический Круиз", 2, 4, 14, EURO, crowd);
        boardGameService.create("Бессознательное", 2, 4, 14, EURO, gaga);
        boardGameService.create("Полис", 2, 2, 14, EURO, gaga);
        boardGameService.create("Племена Ветра", 2, 4, 12, EURO, cosmo);
        boardGameService.create("Pampero", 2, 4, 14, EURO, cosmo);

        // Семейная
        boardGameService.create("Гармония", 1, 4, 8, FAMILY, crowd);
        boardGameService.create("Зоосад: Вода", 2, 4, 8, FAMILY, crowd);
        boardGameService.create("Медвежий парк", 1, 4, 8, FAMILY, gaga);
        boardGameService.create("Битва десертов", 2, 4, 8, FAMILY, gaga);
        boardGameService.create("Индейцы", 2, 4, 6, FAMILY, cosmo);

        // ККИ
        boardGameService.create("Ascension", 1, 4, 14, CARD_COLLECTION, gaga);
        boardGameService.create("Millennium Blades", 1, 4, 14, CARD_COLLECTION, gaga);

        // Босс-батлер
        boardGameService.create("Primal", 1, 4, 14, BOSS_BATTLER, crowd);
        boardGameService.create("Onward", 2, 4, 12, BOSS_BATTLER, crowd);
        boardGameService.create("Последний Титан", 1, 5, 14, BOSS_BATTLER, gaga);
        boardGameService.create("Непобедимые", 1, 2, 14, BOSS_BATTLER, gaga);

        // Сюжетная RPG
        boardGameService.create("Осквернённый Грааль", 1, 4, 16, STORY_RPG, crowd);
        boardGameService.create("Tidal Blades 2", 1, 4, 12, STORY_RPG, crowd);
        boardGameService.create("Kinfire Chronicles", 1, 4, 14, STORY_RPG, gaga);

        log.info("[DataLoader] Board games have been created");
    }
}
