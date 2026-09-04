package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum Professions {

    IT(1, "IT / Разработка / Технологии"),
    DESIGN(2, "Дизайн и творчество"),
    ARTS(3, "Искусство и развлечения"),
    MARKETING(4, "Маркетинг и реклама"),
    SALES(5, "Продажи и торговля"),
    EDUCATION(6, "Образование и наука"),
    MEDICINE(7, "Медицина и здравоохранение"),
    LAW(8, "Юриспруденция"),
    FINANCE(9, "Финансы и бухгалтерия"),
    HR(10, "HR / Управление персоналом"),
    CONSTRUCTION(11, "Строительство и архитектура"),
    MANUFACTURING(12, "Производство и инженерия"),
    TRANSPORT(13, "Транспорт и логистика"),
    SERVICES(14, "Сфера услуг и туризм"),
    FOOD(15, "Общепит и кулинария"),
    BEAUTY(16, "Красота и фитнес"),
    MEDIA(17, "Медиа и журналистика"),
    GOVERNMENT(18, "Госслужба и безопасность"),
    AGRICULTURE(19, "Сельское хозяйство"),
    PSYCHOLOGY(20, "Психология и социальная работа"),
    STUDENT(21, "Студент"),
    UNEMPLOYED(22, "Временно не работаю / в поиске"),
    HOUSEWIFE(23, "Домохозяйка/домохозяин"),
    ENTREPRENEUR(24, "Предприниматель / Бизнесмен"),
    RETIREE(25, "Пенсионер"),
    NA(9999, "Не указано");

    private static final Map<Integer, Professions> BY_ID = new HashMap<>();

    public static final List<ProfessionsDto> CATEGORIES = new ArrayList<>();

    static {
        for (Professions profession : values()) {
            BY_ID.put(profession.id, profession);
            CATEGORIES.add(new ProfessionsDto(profession.id, profession.name));
        }
    }

    private final Integer id;

    private final String name;

    Professions(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Professions fromId(Integer id) {

        if (id == null) return null;
        Professions result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Professions ID: " + id);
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
    public static class ProfessionsDto {

        private final Integer id;

        private final String name;

        public ProfessionsDto(Integer id, String name) {

            this.id = id;
            this.name = name;
        }
    }

}
