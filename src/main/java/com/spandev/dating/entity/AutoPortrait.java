package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "auto_portrait", schema = "v1")
public class AutoPortrait {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "AUTO_PORTRAIT_SEQ")
    @SequenceGenerator(name = "AUTO_PORTRAIT_SEQ", sequenceName = "v1.AUTO_PORTRAIT_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Ваше образование
    @Column(name = "education")
    private String portraitEducation;

    // Любимая музыка
    @Column(name = "music")
    private String music;

    // Любимые фильмы
    @Column(name = "films")
    private String films;

    // Любимые книги
    @Column(name = "books")
    private String books;

    // Любимые блюда
    @Column(name = "dishes")
    private String dishes;

    // Любимые города и страны
    @Column(name = "cities")
    private String cities;

    // Любимые цветы - выводится для девушки
    @Column(name = "flowers")
    private String flowers;

    // Любимые занятия
    @Column(name = "activities")
    private String activities;

    // Любимые места
    @Column(name = "places")
    private String places;

    // Самое хорошее в жизни
    @Column(name = "best_in_life")
    private String bestInLife;

    // Самое ужасное в жизни
    @Column(name = "worse_in_life")
    private String worseInLife;

    // Какие качества вы цените в людях
    @Column(name = "qualities_in_people")
    private String qualitiesInPeople;

    // Что вы могли бы простить, а что нет
    @Column(name = "can_forgive")
    private String canForgive;

    // Какое место занимает в вашей жизни религия
    @Column(name = "religion")
    private String religion;

    // Ваши достоинства
    @Column(name = "u_best")
    private String uBest;

    // Ваши недостатки
    @Column(name = "u_worse")
    private String uWorse;

    // Чем интересна ваша работа
    @Column(name = "u_work")
    private String uWork;

    // Самый авантюрный поступок
    @Column(name = "avantur_act")
    private String avanturAct;

    // Как вы относитесь к мату
    @Column(name = "swear")
    private String swear;
}
