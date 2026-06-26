package ru.vtvhw.spring.bgcatalog.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum Genre {
    EURO("Евро"),
    FAMILY("Семейная"),
    CARD_COLLECTION("ККИ"),
    BOSS_BATTLER("Босс-батлер"),
    STORY_RPG("Сюжетная RPG");

    private final String russianName;
}
