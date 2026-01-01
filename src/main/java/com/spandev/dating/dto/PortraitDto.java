package com.spandev.dating.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PortraitDto implements Serializable {

    @JsonProperty("userId")
    private Long userId;

    // === 1. ФУНДАМЕНТ: ПРОШЛОЕ, ОБРАЗОВАНИЕ, МИРОВОЗЗРЕНИЕ ===

    @JsonProperty("background")
    private String background; // Бэкграунд (образование, знания)

    @JsonProperty("worldView")
    private String worldView; // Мировоззрение и базовые ценности

    @JsonProperty("lifeMotto")
    private String lifeMotto; // Жизненный девиз

    @JsonProperty("formativeEvent")
    private String formativeEvent; // Формирующее событие

    @JsonProperty("successDefinition")
    private String successDefinition; // Критерий успеха

    // === 2. ЛИЧНОСТЬ: ЧЕРТЫ ХАРАКТЕРА И ПРИНЦИПЫ ===

    @JsonProperty("strengths")
    private String strengths; // Ваши сильные стороны

    @JsonProperty("growthAreas")
    private String growthAreas; // Над чем вы работаете. Какие качества хотите развить?

    @JsonProperty("valuedQualitiesInOthers")
    private String valuedQualitiesInOthers; // Какие качества вы цените в людях

    @JsonProperty("forgivenessBoundaries")
    private String forgivenessBoundaries; // Что вы точно не потерпите в отношениях?

    @JsonProperty("conflictStyle")
    private String conflictStyle; // Как вы ведете себя в конфликтах?

    @JsonProperty("communicationFormats")
    private String communicationFormats; // Удобные форматы общения (сообщения/звонки/встречи)

    // === 3. ПОВСЕДНЕВНОСТЬ: РАБОТА, ОТДЫХ И ПРИВЫЧКИ ===

    @JsonProperty("workPassion")
    private String workPassion; // Что вас вдохновляет в работе (главном занятии)?

    @JsonProperty("hobbies")
    private String hobbies; // Любимые занятия

    @JsonProperty("energySources")
    private String energySources; // Источник энергии: что заряжает

    @JsonProperty("energyDrains")
    private String energyDrains; // Что вас истощает?

    @JsonProperty("morningRitual")
    private String morningRitual; // Идеальное утро. Как начинается ваш лучший день?

    @JsonProperty("weekendIdeal")
    private String weekendIdeal; // Идеальные выходные

    @JsonProperty("digitalLife")
    private String digitalLife; // Часто ли в телефоне/компьютере? Отдыхаете ли от гаджетов?

    // === 4. ВКУСЫ И ПРЕДПОЧТЕНИЯ: ЧТО МЕНЯ ВДОХНОВЛЯЕТ ===

    @JsonProperty("culturalTaste")
    private String culturalTaste; // Что вас вдохновляет (кино, музыка, книги)

    @JsonProperty("foodPreferences")
    private String foodPreferences; // Отношение к еде. Любимая кухня, отношение к готовке

    @JsonProperty("travelStyle")
    private String travelStyle; // Как вы любите отдыхать?

    @JsonProperty("specialPlaces")
    private String specialPlaces; // Места, где вы чувствуете себя "в своей тарелке"

    @JsonProperty("sensoryPreferences")
    private String sensoryPreferences; // Что радует ваши чувства? Любимые запахи, текстуры, звуки

    @JsonProperty("favoriteFlowers")
    private String favoriteFlowers; // Любимые цветы - выводится для девушки

    // === 5. ЖИЗНЕННЫЙ ОПЫТ И ПОСТУПКИ ===

    @JsonProperty("proudestMoment")
    private String proudestMoment; // Момент, которым вы гордитесь

    @JsonProperty("adventurousAct")
    private String adventurousAct; // Самый смелый поступок

    @JsonProperty("childhoodDream")
    private String childhoodDream; // О чем вы мечтали в детстве

    @JsonProperty("currentDream")
    private String currentDream; // О чем мечтаете сейчас

    @JsonProperty("happinessDefinition")
    private String happinessDefinition; // Из чего складывается ваше счастье

    @JsonProperty("fears")
    private String fears; // Чего вы боитесь или чего избегаете

    // === 6. ГИПОТЕТИЧЕСКОЕ И ФИЛОСОФСКОЕ ===

    @JsonProperty("chosenSuperpower")
    private String chosenSuperpower; // Сверхспособность

    @JsonProperty("timeTravelDestination")
    private String timeTravelDestination; // Машина времени: пункт назначения

    @JsonProperty("dreamDinnerGuest")
    private String dreamDinnerGuest; // Разговор с любым человеком

    @JsonProperty("oneRuleAsRuler")
    private String oneRuleAsRuler; // Если бы вы были правителем...

}