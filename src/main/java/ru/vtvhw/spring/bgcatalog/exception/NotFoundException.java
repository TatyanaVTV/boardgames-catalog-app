package ru.vtvhw.spring.bgcatalog.exception;

import java.util.UUID;

public class NotFoundException extends RuntimeException {
    private static final String PUBLISHER = "Издатель";
    private static final String BOARD_GAME = "Настольная игра";

    private NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException publisherNotFound(UUID id) {
        return create(PUBLISHER, id);
    }

    public static NotFoundException publisherNotFound(String name) {
        var message = String.format("Ресурс '%s' с названием '%s' не найден", PUBLISHER, name);
        return new NotFoundException(message);
    }

    public static NotFoundException boardGameNotFound(UUID id) {
        return create(BOARD_GAME, id);
    }

    private static NotFoundException create(String resource, UUID id) {
        var message = String.format("Ресурс '%s' с идентификатором '%s' не найден", resource, id);
        return new NotFoundException(message);
    }
}
