package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum Languages {

    RUSSIAN(1, "Русский"),
    UKRAINIAN(2, "Украинский"),
    BELARUSIAN(3, "Белорусский"),
    POLISH(4, "Польский"),
    CZECH(5, "Чешский"),
    SLOVAK(6, "Словацкий"),
    BULGARIAN(7, "Болгарский"),
    SERBIAN(8, "Сербский"),
    CROATIAN(9, "Хорватский"),
    ENGLISH(10, "Английский"),
    GERMAN(11, "Немецкий"),
    FRENCH(12, "Французский"),
    ITALIAN(13, "Итальянский"),
    SPANISH(14, "Испанский"),
    PORTUGUESE(15, "Португальский"),
    DUTCH(16, "Нидерландский"),
    SWEDISH(17, "Шведский"),
    NORWEGIAN(18, "Норвежский"),
    DANISH(19, "Датский"),
    FINNISH(20, "Финский"),
    CHINESE(21, "Китайский"),
    JAPANESE(22, "Японский"),
    KOREAN(23, "Корейский"),
    THAI(24, "Тайский"),
    VIETNAMESE(25, "Вьетнамский"),
    HINDI(26, "Хинди"),
    BENGALI(27, "Бенгальский"),
    TURKISH(28, "Турецкий"),
    ARABIC(29, "Арабский"),
    HEBREW(30, "Иврит"),
    PERSIAN(31, "Персидский"),
    URDU(32, "Урду"),
    GREEK(33, "Греческий"),
    HUNGARIAN(34, "Венгерский"),
    ROMANIAN(35, "Румынский"),
    INDONESIAN(36, "Индонезийский"),
    MALAY(37, "Малайский"),
    SWAHILI(38, "Суахили"),
    KAZAKH(39, "Казахский"),
    TATAR(40, "Татарский"),
    AZERBAIJANI(41, "Азербайджанский"),
    ARMENIAN(42, "Армянский"),
    GEORGIAN(43, "Грузинский"),
    UZBEK(44, "Узбекский"),
    KYRGYZ(45, "Киргизский"),
    TAJIK(46, "Таджикский"),
    TURKMEN(47, "Туркменский"),
    BASHKIR(48, "Башкирский"),
    CHECHEN(49, "Чеченский"),
    OSSETIAN(50, "Осетинский"),
    NA(9999, "Не указано");

    private static final Map<Integer, Languages> BY_ID = new HashMap<>();

    public static final List<LanguagesDto> CATEGORIES = new ArrayList<>();

    static {
        for (Languages lang : values()) {
            BY_ID.put(lang.id, lang);
            CATEGORIES.add(new LanguagesDto(lang.id, lang.name));
        }
    }

    private final Integer id;

    private final String name;

    Languages(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Languages fromId(Integer id) {

        if (id == null) return null;
        Languages result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Languages ID: " + id);
        }
        return result;
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

    @Override
    public String toString() {

        return name;
    }

    @Getter
    public static class LanguagesDto {

        private final Integer id;

        private final String name;

        public LanguagesDto(Integer id, String name) {

            this.id = id;
            this.name = name;
        }
    }

}
