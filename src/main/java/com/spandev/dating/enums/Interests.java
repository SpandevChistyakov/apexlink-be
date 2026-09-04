package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum Interests {

    SPORT(1, "Спорт", "бег, фитнес, плавание, велосипед, йога, футбол, тренажерный зал"),
    CREATIVITY(2, "Творчество", "рисование, фотография, вязание, handmade, дизайн, написание стихов"),
    COOKING(3, "Кулинария", "готовка, выпечка, кулинарные эксперименты, рестораны"),
    BOOKS(4, "Книги и чтение", "художественная литература, психология, научпоп, саморазвитие"),
    CINEMA(5, "Кино и сериалы", "фильмы, сериалы, кинопремьеры, обсуждение кино"),
    MUSIC(6, "Музыка", "игра на инструментах, пение, концерты, фестивали"),
    TRAVEL(7, "Путешествия", "поездки, походы, природа, пляжи, горы"),
    TECH(8, "Технологии и гаджеты", "IT, смартфоны, умный дом, компьютерные игры"),
    BOARD_GAMES(9, "Настольные игры и головоломки", "шахматы, пазлы, логические игры, D&D"),
    GARDENING(10, "Садоводство и растения", "комнатные цветы, огород, ландшафтный дизайн"),
    PETS(11, "Домашние животные", "кошки, собаки, уход за животными, зоопсихология"),
    EDUCATION(12, "Образование и саморазвитие", "изучение языков, курсы, лекции, финансовая грамотность"),
    FAMILY(13, "Семья и дети", "воспитание, семейные традиции, совместный отдых"),
    HOME(14, "Дом и уют", "ремонт, интерьер, домашние дела, баня, сауна"),
    PARTIES(15, "Общение и вечеринки", "встречи с друзьями, кафе, бары, вечеринки"),
    EXTREME(16, "Экстрим", "скалолазание, экстремальные виды спорта, походы в горы"),
    DANCING(17, "Танцы", "бальные, современные, латина, хип-хоп, бачата"),
    CARS(18, "Автомобили и мотоциклы", "авто, мото, тюнинг, ремонт, путешествия на авто"),
    FASHION(19, "Мода и стиль", "одежда, аксессуары, косметика, уход за собой"),
    BLOGGING(20, "Социальные сети и блогинг", "блог, стриминг, подкасты, создание контента"),
    PSYCHOLOGY(21, "Психология", "личностный рост, коучинг, психология отношений"),
    SCIENCE(22, "Наука", "астрономия, биология, физика, химия, история"),
    FISHING(23, "Рыбалка и охота", "рыбалка, охота, природа, снаряжение"),
    COLLECTING(24, "Коллекционирование", "монеты, марки, статуэтки, вино, винтаж"),
    OUTDOOR(25, "Активный отдых", "ролики, скейтборд, лыжи, коньки, сноуборд"),
    NA(9999, "Не указано", "");

    private static final Map<Integer, Interests> BY_ID = new HashMap<>();

    public static final List<InterestsDto> CATEGORIES = new ArrayList<>();

    static {
        for (Interests interest : values()) {
            BY_ID.put(interest.id, interest);
            CATEGORIES.add(new InterestsDto(interest.id, interest.name, interest.description));
        }
    }

    private final Integer id;

    private final String name;

    private final String description;

    Interests(Integer id, String name, String description) {

        this.id = id;
        this.name = name;
        this.description = description;
    }

    @JsonCreator
    public static Interests fromId(Integer id) {

        if (id == null) return null;
        Interests result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Interests ID: " + id);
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
    public static class InterestsDto {

        private final Integer id;

        private final String name;

        private final String description;

        public InterestsDto(Integer id, String name, String description) {

            this.id = id;
            this.name = name;
            this.description = description;
        }
    }
}