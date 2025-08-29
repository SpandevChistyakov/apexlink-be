package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Sport {

    RUN("RUN"),                     // Бег
    WALK("WALK"),                   // Ходьба
    FITNESS("FITNESS"),             // Фитнес
    SWIMMING("SWIMMING"),           // Плаванье
    VELO("VELO"),                   // Велосипед
    ROLIKI("ROLIKI"),               // Ролики
    SKI("SKI"),                     // Лыжи
    KACHALKA("KACHALKA"),           // Качалка
    EXTRIM("EXTRIM"),               // Экстрим
    FIGHTING("FIGHTING"),           // Единоборства
    YOGA("YOGA"),                   // Йога
    TEAMPLAY("TEAMPLAY"),           // Командные игры
    DANCING("DANCING"),             // Танцы
    FOOTBALL("FOOTBALL"),           // Футбол
    VOLLEYBALL("VOLLEYBALL"),       // Волейбол
    HOKEY("HOKEY"),                 // Хоккей
    SKATES("SKATES"),               // Коньки
    PILATES("PILATES"),             // Пилатес
    GYMNASTIC("GYMNASTIC"),         // Гимнастика
    CLIMBING("CLIMBING"),           // Скалолазанье
    STREETWORKOUT("STREETWORKOUT"); // Стрит воркаут

    private final String code;

    Sport(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Sport fromCode(String code) {

        if (code == null) return null;
        for (Sport l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Sport code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
