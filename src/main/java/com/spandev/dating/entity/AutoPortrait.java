package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "auto_portrait", schema = "v1")
public class AutoPortrait {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "AUTO_PORTRAIT_SEQ")
    @SequenceGenerator(name = "AUTO_PORTRAIT_SEQ", sequenceName = "v1.AUTO_PORTRAIT_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true, updatable = false)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_auto_portrait_user")
    )
    private User user;

    // === 1. ФУНДАМЕНТ: ПРОШЛОЕ, ОБРАЗОВАНИЕ, МИРОВОЗЗРЕНИЕ ===

    @Column(name = "education", length = 500)
    private String education; // Ваше образование

    @Column(name = "religion_importance", length = 500)
    private String religionImportance; // Какое место занимает в вашей жизни религия

    @Column(name = "life_motto", length = 500)
    private String lifeMotto; // Жизненный девиз

    @Column(name = "formative_event", length = 500)
    private String formativeEvent; // Формирующее событие

    @Column(name = "success_definition", length = 500)
    private String successDefinition; // Критерий успеха

    // === 2. ЛИЧНОСТЬ: ЧЕРТЫ ХАРАКТЕРА И ПРИНЦИПЫ ===

    @Column(name = "virtues", length = 500)
    private String virtues; // Ваши достоинства

    @Column(name = "flaws", length = 500)
    private String flaws; // Ваши недостатки

    @Column(name = "valued_qualities_in_others", length = 500)
    private String valuedQualitiesInOthers; // Какие качества вы цените в людях

    @Column(name = "forgiveness_boundaries", length = 500)
    private String forgivenessBoundaries; // Что вы могли бы простить, а что нет

    @Column(name = "dealbreakers_in_people", length = 500)
    private String dealbreakersInPeople; // Неприемлемое в людях

    @Column(name = "conflict_style", length = 500)
    private String conflictStyle; // В конфликте я...

    // === 3. ПОВСЕДНЕВНОСТЬ: РАБОТА, ОТДЫХ И ПРИВЫЧКИ ===

    @Column(name = "work_passion", length = 500)
    private String workPassion; // Чем интересна ваша работа

    @Column(name = "hobbies", length = 500)
    private String hobbies; // Любимые занятия

    @Column(name = "energy_sources_drains", length = 500)
    private String energySourcesDrains; // Источник энергии: что заряжает и что истощает

    @Column(name = "morning_ritual", length = 500)
    private String morningRitual; // Утренний ритуал

    @Column(name = "attitude_to_swearing", length = 500)
    private String attitudeToSwearing; // Как вы относитесь к мату

    @Column(name = "opinion_on_tv", length = 500)
    private String opinionOnTv; // Что вам нравится или не нравится в телевизоре

    // === 4. ВКУСЫ И ПРЕДПОЧТЕНИЯ: ЧТО МЕНЯ ВДОХНОВЛЯЕТ ===

    @Column(name = "favorite_music", length = 500)
    private String favoriteMusic; // Любимая музыка

    @Column(name = "favorite_movies", length = 500)
    private String favoriteMovies; // Любимые фильмы

    @Column(name = "favorite_books", length = 500)
    private String favoriteBooks; // Любимые книги

    @Column(name = "favorite_food", length = 500)
    private String favoriteFood; // Любимые блюда

    @Column(name = "nostalgic_food", length = 500)
    private String nostalgicFood; // Вкус детства

    @Column(name = "favorite_places", length = 500)
    private String favoritePlaces; // Любимые города и страны

    @Column(name = "special_places", length = 500)
    private String specialPlaces; // Любимые места (конкретные локации)

    @Column(name = "favorite_scent", length = 500)
    private String favoriteScent; // Любимый запах

    @Column(name = "favorite_flowers", length = 500)
    private String favoriteFlowers; // Любимые цветы - выводится для девушки

    // === 5. ЖИЗНЕННЫЙ ОПЫТ И ПОСТУПКИ ===

    @Column(name = "most_adventurous_act", length = 500)
    private String mostAdventurousAct; // Самый авантюрный поступок

    @Column(name = "childhood_dream_job", length = 500)
    private String childhoodDreamJob; // Детская мечта (профессия)

    @Column(name = "happiness_definition", length = 500)
    private String happinessDefinition; // Определение счастья

    @Column(name = "best_in_life", length = 500)
    private String bestInLife; // Самое хорошее в жизни

    @Column(name = "worst_in_life", length = 500)
    private String worstInLife; // Самое ужасное в жизни

    @Column(name = "biggest_fear", length = 500)
    private String biggestFear; // Главный страх

    // === 6. ГИПОТЕТИЧЕСКОЕ И ФИЛОСОФСКОЕ ===

    @Column(name = "chosen_superpower", length = 500)
    private String chosenSuperpower; // Сверхспособность

    @Column(name = "time_travel_destination", length = 500)
    private String timeTravelDestination; // Машина времени: пункт назначения

    @Column(name = "dream_dinner_guest", length = 500)
    private String dreamDinnerGuest; // Разговор с любым человеком

    @Column(name = "one_rule_as_ruler", length = 500)
    private String oneRuleAsRuler; // Если бы вы были правителем...

    // === МЕТАДАННЫЕ ===

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version = 0;

}