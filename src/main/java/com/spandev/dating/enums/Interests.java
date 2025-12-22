package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Getter
public enum Interests {

    // Развлечения и отдых
    MOVIES_AND_SERIES(1, "Кино и сериалы"),
    VIDEO_GAMES(2, "Видеоигры"),
    BOARD_GAMES(3, "Настольные игры"),
    SHOPPING(4, "Шопинг"),
    CAFES_AND_RESTAURANTS(5, "Кафе и рестораны"),
    PICNICS(6, "Пикники"),
    BARBECUE(7, "Барбекю"),
    PARTIES_WITH_FRIENDS(8, "Вечеринки с друзьями"),
    KARAOKE(9, "Караоке"),
    HOME_GATHERINGS(10, "Домашние посиделки"),
    NATURE_AND_WALKS(11, "Природа и прогулки"),
    BEACH_VACATION(12, "Пляжный отдых"),
    COUNTRY_TRIPS(13, "Загородные поездки"),
    ATTENDING_EVENTS(14, "Посещение мероприятий"),
    FESTIVALS(15, "Фестивали"),
    CONCERTS(16, "Концерты"),
    EXHIBITIONS(17, "Выставки"),
    CITY_HOLIDAYS(18, "Городские праздники"),

    // Творчество и рукоделие
    KNITTING_AND_EMBROIDERY(19, "Вязание и вышивание"),
    SEWING(20, "Шитье"),
    COOKING(21, "Приготовление еды"),
    BAKING(22, "Выпечка"),
    PHOTOGRAPHY(23, "Фотография"),
    DRAWING(24, "Рисование"),
    SINGING(25, "Пение"),
    PLAYING_GUITAR(26, "Игра на гитаре"),
    DANCING(27, "Танцы"),
    ACTING(28, "Актёрское мастерство"),
    WRITING_POETRY(29, "Сочинение стихов"),
    BLOGGING(30, "Блогинг"),
    GARDENING(31, "Садоводство"),
    VEGETABLE_GARDENING(32, "Огородничество"),
    HOUSEPLANTS(33, "Комнатные растения"),
    HOME_DECORATION(34, "Украшение дома"),
    HANDMADE_GIFTS(35, "Handmade подарки"),
    CULINARY_EXPERIMENTS(36, "Кулинарные эксперименты"),
    HOME_PRESERVES(37, "Домашние заготовки"),

    // Образование и развитие
    READING_BOOKS(38, "Чтение книг"),
    LEARNING_LANGUAGES(39, "Изучение языков"),
    HISTORY(40, "История"),
    PSYCHOLOGY(41, "Психология"),
    PERSONAL_GROWTH(42, "Личностный рост"),
    LECTURES_AND_SEMINARS(43, "Лекции и семинары"),
    FINANCIAL_LITERACY(44, "Финансовая грамотность"),
    HEALTHY_EATING(45, "Здоровое питание"),
    MEDITATION(46, "Медитация"),

    // Дом и семья
    CHILD_UPBRINGING(47, "Воспитание детей"),
    FAMILY_TRADITIONS(48, "Семейные традиции"),
    FAMILY_VACATION(49, "Совместный отдых"),
    PETS(50, "Домашние животные"),
    DIY_REPAIRS(51, "Ремонт своими руками"),
    FAMILY_COOKING(52, "Готовка для семьи"),
    HOSTING_GUESTS(53, "Приём гостей"),
    COSMETICS_AND_CARE(54, "Косметика и уход"),
    FASHION_AND_STYLE(55, "Мода и стиль"),
    FAMILY_HOLIDAYS(56, "Семейные праздники"),
    FAMILY_RELATIONS(57, "Родственные связи"),
    HOME_COMFORT(58, "Домашний уют"),

    // Технологии и современное
    HOME_CINEMA(59, "Домашний кинотеатр"),
    MUSIC_SYSTEM(60, "Музыкальная система"),
    SMART_HOME(61, "Умный дом"),
    GADGETS_AND_TECH(62, "Гаджеты и техника"),
    SMARTPHONES_AND_APPS(63, "Смартфоны и приложения"),
    SOCIAL_MEDIA(64, "Социальные сети"),
    MESSENGERS(65, "Мессенджеры"),
    ONLINE_SHOPPING(66, "Онлайн-покупки"),
    INTERNET_BANKING(67, "Интернет-банкинг"),
    DIGITAL_PHOTOGRAPHY(68, "Цифровая фотография"),
    VIDEO_EDITING(69, "Видеомонтаж"),
    COMPUTER_GAMES(70, "Компьютерные игры"),
    STREAMING(71, "Стриминг"),
    PODCASTS(72, "Подкасты"),
    E_BOOKS(73, "Электронные книги"),
    SMART_WATCHES(74, "Умные часы"),
    TECH_NOVELTIES(75, "Технические новинки"),

    // Спорт
    RUNNING(76, "Бег"),
    WALKING(77, "Ходьба"),
    FITNESS(78, "Фитнес"),
    SWIMMING(79, "Плаванье"),
    CYCLING(80, "Велосипед"),
    ROLLER_SKATING(81, "Ролики"),
    SKIING(82, "Лыжи"),
    GYM(83, "Качалка"),
    EXTREME_SPORTS(84, "Экстрим"),
    MARTIAL_ARTS(85, "Единоборства"),
    YOGA(86, "Йога"),
    TEAM_GAMES(87, "Командные игры"),
    DANCING_SPORT(88, "Танцы"),
    FOOTBALL(89, "Футбол"),
    VOLLEYBALL(90, "Волейбол"),
    HOCKEY(91, "Хоккей"),
    SKATING(92, "Коньки"),
    PILATES(93, "Пилатес"),
    GYMNASTICS(94, "Гимнастика"),
    ROCK_CLIMBING(95, "Скалолазанье"),
    WORKOUT(96, "Воркаут"),

    // Популярные хобби
    CARS(97, "Автомобиль"),
    MOTORCYCLES(98, "Мотоцикл"),
    BICYCLES(99, "Велосипед"),
    COLLECTING(100, "Коллекционирование"),
    MODELING(101, "Моделирование"),
    PUZZLES(102, "Пазлы"),
    CROSSWORDS(103, "Кроссворды"),
    BRAIN_TEASERS(104, "Головоломки"),
    ASTROLOGY(105, "Астрология"),
    HOROSCOPES(106, "Гороскопы"),
    FOLK_SIGNS(107, "Народные приметы"),
    FORTUNE_TELLING(108, "Гадания"),
    FOLK_MEDICINE(109, "Народная медицина"),
    HERBALISM(110, "Травничество"),
    BATH_AND_SAUNA(111, "Баня и сауна"),
    HARDENING(112, "Закаливание"),
    MASSAGE(113, "Массаж"),
    AROMATHERAPY(114, "Ароматерапия"),
    FENG_SHUI(115, "Фэн-шуй"),
    INTERIOR_DESIGN(116, "Интерьерный дизайн"),
    LANDSCAPE_DESIGN(117, "Ландшафтный дизайн"),

    // Не указано
    NA(9999, "Не указано");

    private static final Map<Integer, Interests> BY_ID = new HashMap<>();

    static {
        for (Interests interest : values()) {
            BY_ID.put(interest.id, interest);
        }
    }

    private final Integer id;

    private final String name;

    Interests(Integer id, String name) {

        this.id = id;
        this.name = name;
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
}