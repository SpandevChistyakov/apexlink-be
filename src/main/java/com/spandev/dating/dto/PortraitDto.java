package com.spandev.dating.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class PortraitDto {

    @JsonProperty("user")
    private Long user;

    // Ваше образование
    @JsonProperty("portraitEducation")
    private String portraitEducation;

    // Любимая музыка
    @JsonProperty("music")
    private String music;

    // Любимые фильмы
    @JsonProperty("films")
    private String films;

    // Любимые книги
    @JsonProperty("books")
    private String books;

    // Любимые блюда
    @JsonProperty("dishes")
    private String dishes;

    // Любимые города и страны
    @JsonProperty("cities")
    private String cities;

    // Любимые цветы
    @JsonProperty("flowers")
    private String flowers;

    // Любимые занятия
    @JsonProperty("activities")
    private String activities;

    // Любимые места
    @JsonProperty("places")
    private String places;

    // Самое хорошее в жизни
    @JsonProperty("bestInLife")
    private String bestInLife;

    // Самое ужасное в жизни
    @JsonProperty("worseInLife")
    private String worseInLife;

    // Какие качества вы цените в людях
    @JsonProperty("qualitiesInPeople")
    private String qualitiesInPeople;

    // Что вы могли бы простить, а что нет
    @JsonProperty("canForgive")
    private String canForgive;

    // Какое место занимает в вашей жизни религия
    @JsonProperty("religion")
    private String religion;

    // Ваши достоинства
    @JsonProperty("uBest")
    private String uBest;

    // Ваши недостатки
    @JsonProperty("uWorse")
    private String uWorse;

    // Чем интересна ваша работа
    @JsonProperty("uWork")
    private String uWork;

    // Самый авантюрный поступок
    @JsonProperty("avanturAct")
    private String avanturAct;

    // Как вы относитесь к мату
    @JsonProperty("swear")
    private String swear;
}
