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

    @JsonProperty("hobbies")
    private String hobbies; // Любимые занятия

    @JsonProperty("weekendIdeal")
    private String weekendIdeal; // Идеальные выходные

    @JsonProperty("culturalTaste")
    private String culturalTaste; // Что вас вдохновляет (кино, музыка, книги)

    @JsonProperty("currentDream")
    private String currentDream; // О чем мечтаете

    @JsonProperty("workPassion")
    private String workPassion; // Что вас вдохновляет в работе (главном занятии)?

    // === 6. ГИПОТЕТИЧЕСКОЕ И ФИЛОСОФСКОЕ ===

    @JsonProperty("chosenSuperpower")
    private String chosenSuperpower; // Сверхспособность

    @JsonProperty("timeTravelDestination")
    private String timeTravelDestination; // Машина времени: пункт назначения

    @JsonProperty("dreamDinnerGuest")
    private String dreamDinnerGuest; // Разговор с любым человеком, когда-либо жившим на земле

    @JsonProperty("oneRuleAsRuler")
    private String oneRuleAsRuler; // Если бы вы были правителем...

}