package com.spandev.dating.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.spandev.dating.entity.User;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL) // Не сериализуем null поля
public class PortraitDto {

    @JsonProperty("user")
    private Long user;

    // === 1. ФУНДАМЕНТ: ПРОШЛОЕ, ОБРАЗОВАНИЕ, МИРОВОЗЗРЕНИЕ ===

    @JsonProperty("education")
    private String education; // Ваше образование

    @JsonProperty("religionImportance")
    private String religionImportance; // Какое место занимает в вашей жизни религия

    @JsonProperty("lifeMotto")
    private String lifeMotto; // Жизненный девиз

    @JsonProperty("formativeEvent")
    private String formativeEvent; // Формирующее событие

    @JsonProperty("successDefinition")
    private String successDefinition; // Критерий успеха

    // === 2. ЛИЧНОСТЬ: ЧЕРТЫ ХАРАКТЕРА И ПРИНЦИПЫ ===

    @JsonProperty("virtues")
    private String virtues; // Ваши достоинства

    @JsonProperty("flaws")
    private String flaws; // Ваши недостатки

    @JsonProperty("valuedQualitiesInOthers")
    private String valuedQualitiesInOthers; // Какие качества вы цените в людях

    @JsonProperty("forgivenessBoundaries")
    private String forgivenessBoundaries; // Что вы могли бы простить, а что нет

    @JsonProperty("dealbreakersInPeople")
    private String dealbreakersInPeople; // Неприемлемое в людях

    @JsonProperty("conflictStyle")
    private String conflictStyle; // В конфликте я...

    // === 3. ПОВСЕДНЕВНОСТЬ: РАБОТА, ОТДЫХ И ПРИВЫЧКИ ===

    @JsonProperty("workPassion")
    private String workPassion; // Чем интересна ваша работа

    @JsonProperty("hobbies")
    private String hobbies; // Любимые занятия

    @JsonProperty("energySourcesDrains")
    private String energySourcesDrains; // Источник энергии: что заряжает и что истощает

    @JsonProperty("morningRitual")
    private String morningRitual; // Утренний ритуал

    @JsonProperty("attitudeToSwearing")
    private String attitudeToSwearing; // Как вы относитесь к мату

    @JsonProperty("opinionOnTv")
    private String opinionOnTv; // Что вам нравится или не нравится в телевизоре

    // === 4. ВКУСЫ И ПРЕДПОЧТЕНИЯ: ЧТО МЕНЯ ВДОХНОВЛЯЕТ ===

    @JsonProperty("favoriteMusic")
    private String favoriteMusic; // Любимая музыка

    @JsonProperty("favoriteMovies")
    private String favoriteMovies; // Любимые фильмы

    @JsonProperty("favoriteBooks")
    private String favoriteBooks; // Любимые книги

    @JsonProperty("favoriteFood")
    private String favoriteFood; // Любимые блюда

    @JsonProperty("nostalgicFood")
    private String nostalgicFood; // Вкус детства

    @JsonProperty("favoritePlaces")
    private String favoritePlaces; // Любимые города и страны

    @JsonProperty("specialPlaces")
    private String specialPlaces; // Любимые места (конкретные локации)

    @JsonProperty("favoriteScent")
    private String favoriteScent; // Любимый запах

    @JsonProperty("favoriteFlowers")
    private String favoriteFlowers; // Любимые цветы - выводится для девушки

    // === 5. ЖИЗНЕННЫЙ ОПЫТ И ПОСТУПКИ ===

    @JsonProperty("mostAdventurousAct")
    private String mostAdventurousAct; // Самый авантюрный поступок

    @JsonProperty("childhoodDreamJob")
    private String childhoodDreamJob; // Детская мечта (профессия)

    @JsonProperty("happinessDefinition")
    private String happinessDefinition; // Определение счастья

    @JsonProperty("bestInLife")
    private String bestInLife; // Самое хорошее в жизни

    @JsonProperty("worstInLife")
    private String worstInLife; // Самое ужасное в жизни

    @JsonProperty("biggestFear")
    private String biggestFear; // Главный страх

    // === 6. ГИПОТЕТИЧЕСКОЕ И ФИЛОСОФСКОЕ ===

    @JsonProperty("chosenSuperpower")
    private String chosenSuperpower; // Сверхспособность

    @JsonProperty("timeTravelDestination")
    private String timeTravelDestination; // Машина времени: пункт назначения

    @JsonProperty("dreamDinnerGuest")
    private String dreamDinnerGuest; // Разговор с любым человеком

    @JsonProperty("oneRuleAsRuler")
    private String oneRuleAsRuler; // Если бы вы были правителем...

    // === МЕТАДАННЫЕ (опционально, можно не включать в API) ===

    @JsonProperty("createdAt")
    private String createdAt; // Дата создания

    @JsonProperty("updatedAt")
    private String updatedAt; // Дата обновления
}