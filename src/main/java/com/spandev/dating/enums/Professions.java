package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Professions {

    // IT и технологии
    PROGRAMMING_AND_DEVELOPMENT(1, "Программирование и разработка"),
    QA_TESTING(2, "Тестирование (QA)"),
    DATA_SCIENCE_AND_ANALYTICS(3, "Data Science и аналитика"),
    CYBERSECURITY(4, "Кибербезопасность"),
    TECH_SUPPORT(5, "Техподдержка"),
    UI_UX_DESIGN(6, "Дизайн (UI/UX)"),
    SYSTEM_ADMINISTRATION(7, "Системное администрирование"),

    // Строительство и ремонт
    ARCHITECTURE_AND_DESIGN(8, "Архитектура и проектирование"),
    FINISHING_WORKS(9, "Отделочные работы"),
    TURNKEY_REPAIR(10, "Ремонт под ключ"),
    LANDSCAPING(11, "Благоустройство территорий"),
    SUPERVISION_AND_EXPERTISE(12, "Надзор и экспертиза"),
    INTERIOR_DESIGN(13, "Дизайн интерьеров"),

    // Торговля и продажи
    RETAIL(14, "Ритейл (розничная торговля)"),
    WHOLESALE(15, "Оптовая торговля"),
    E_COMMERCE(16, "Электронная коммерция (E-commerce)"),
    PROCUREMENT(17, "Закупки"),
    SALES_REPRESENTATIVES(18, "Торговые представители"),

    // Маркетинг, реклама и PR
    DIGITAL_MARKETING(19, "Цифровой маркетинг (SMM, SEO)"),
    CONTENT_MARKETING(20, "Контент-маркетинг"),
    BRAND_MANAGEMENT(21, "Бренд-менеджмент"),
    ADVERTISING_AGENCY(22, "Рекламное агентство"),
    COPYWRITING(23, "Копирайтинг"),

    // Транспорт и логистика
    FREIGHT_TRANSPORTATION(24, "Грузоперевозки"),
    WAREHOUSE_LOGISTICS(25, "Складская логистика (Warehouse)"),
    FOREIGN_TRADE(26, "ВЭД (внешнеэкономическая деятельность)"),
    PASSENGER_TRANSPORTATION(27, "Пассажирские перевозки"),
    COURIER_SERVICES(28, "Курьерские услуги"),

    // Финансы и бухгалтерия
    BANKING(29, "Банковское дело"),
    INVESTMENTS(30, "Инвестиции"),
    INSURANCE(31, "Страхование"),
    AUDIT_AND_CONSULTING(32, "Аудит и консалтинг"),
    TAXATION(33, "Налоги"),

    // Управление персоналом (HR)
    RECRUITMENT(34, "Рекрутинг"),
    TRAINING_AND_DEVELOPMENT(35, "Обучение и развитие (Training & Development)"),
    HR_BRAND(36, "HR-бренд"),
    PERSONNEL_ASSESSMENT(37, "Оценка персонала"),

    // Медицина и фармацевтика
    MEDICAL_PRACTICE(38, "Лечебное дело (врачи, медсёстры)"),
    PHARMACY(39, "Фармация (провизоры, фармацевты)"),
    VETERINARY_MEDICINE(40, "Ветеринария"),
    MEDICAL_REPRESENTATIVES(41, "Медицинские представители"),
    MEDICAL_EQUIPMENT_AND_TECHNOLOGY(42, "Оборудование и технологии"),

    // Образование
    SCHOOL_EDUCATION(43, "Школьное образование"),
    HIGHER_EDUCATION(44, "Высшее образование"),
    ADDITIONAL_EDUCATION(45, "Дополнительное образование"),
    EARLY_CHILDHOOD_EDUCATION(46, "Раннее развитие (дошкольное)"),
    CORPORATE_TRAINING(47, "Корпоративное обучение"),
    TUTORING(48, "Репетиторство"),

    // Искусство, медиа и развлечения
    FILM_AND_TV_PRODUCTION(49, "Кино и телепроизводство"),
    MUSIC_INDUSTRY(50, "Музыкальная индустрия"),
    PUBLISHING(51, "Издательское дело"),
    JOURNALISM(52, "Журналистика"),
    ANIMATION_AND_GAME_DEV(53, "Анимация и геймдев (игровая индустрия)"),

    // Сфера услуг
    BEAUTY_AND_CARE(54, "Красота и уход (косметология, парикмахерские)"),
    FITNESS_AND_WELLNESS(55, "Фитнес и оздоровление"),
    TOURISM_AND_HOSPITALITY(56, "Туризм и гостеприимство (отели, турагентства)"),
    FOOD_SERVICE(57, "Общественное питание (рестораны, кафе, кейтеринг)"),
    HOUSEHOLD_SERVICES(58, "Бытовые услуги (химчистки, ателье, ремонт обуви/техники)"),

    // Госслужба и силовые структуры
    MUNICIPAL_MANAGEMENT(59, "Муниципальное управление"),
    LAW_ENFORCEMENT(60, "Правоохранительные органы (МВД)"),
    EMERGENCY_SERVICES(61, "Служба спасения (МЧС)"),
    MILITARY_SERVICE_AND_DEFENSE(62, "Военная служба и ВПК (ОПК)"),
    SOCIAL_WORK(63, "Социальная работа"),

    // Производство и инженерия
    LIGHT_INDUSTRY(64, "Легкая промышленность (одежда, обувь)"),
    FOOD_INDUSTRY(65, "Пищевая промышленность"),
    MECHANICAL_ENGINEERING(66, "Машиностроение"),
    ENERGY_AND_UTILITIES(67, "Энергетика и ЖКХ"),
    MINING_INDUSTRY(68, "Добывающая промышленность"),
    ENGINEERING_SPECIALTIES(69, "Инженерные специальности"),
    QUALITY_CONTROL(70, "Контроль качества (ОТК)"),

    // Юриспруденция и консалтинг
    CORPORATE_LAW(71, "Корпоративное право"),
    REAL_ESTATE_AND_TRANSACTIONS(72, "Недвижимость и сделки"),
    TAX_LAW(73, "Налоговое право"),

    // Сельское и лесное хозяйство
    CROP_PRODUCTION(74, "Растениеводство"),
    LIVESTOCK_FARMING(75, "Животноводство"),
    AGRONOMY(76, "Агрономия"),
    WINEMAKING(77, "Виноделие"),

    // Наука и исследования
    FUNDAMENTAL_SCIENCE(78, "Фундаментальная наука"),
    RESEARCH_AND_DEVELOPMENT(79, "Прикладные исследования и разработки (R&D)"),
    LABORATORY_DIAGNOSTICS(80, "Лабораторная диагностика"),

    // Другое
    FREELANCE(81, "Фриланс"),
    HOUSEWORK(82, "Домохозяйство"),
    TEMPORARILY_UNEMPLOYED(83, "Временно не работает"),
    STUDENT(84, "Студент"),
    RETIREE(85, "Пенсионер"),
    PRIVATE_ENTREPRENEUR(86, "Частный предприниматель (малый бизнес)"),
    SELF_EMPLOYED(87, "Самозанятый"),

    NA(9999, "Не указано");

    private static final Map<Integer, Professions> BY_ID = new HashMap<>();

    static {
        for (Professions profession : values()) {
            BY_ID.put(profession.id, profession);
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

}
