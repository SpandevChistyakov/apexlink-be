package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "auto_portrait", schema = "v1")
public class AutoPortrait {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "auto_portrait_seq")
    @SequenceGenerator(name = "auto_portrait_seq", sequenceName = "v1.auto_portrait_seq", allocationSize = 1)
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

    @Column(name = "background", length = 500)
    private String background; // Бэкграунд (образование, знания)

    @Column(name = "world_view", length = 500)
    private String worldView; // Мировоззрение и базовые ценности

    @Column(name = "life_motto", length = 500)
    private String lifeMotto; // Жизненный девиз

    @Column(name = "formative_event", length = 500)
    private String formativeEvent; // Формирующее событие

    @Column(name = "success_definition", length = 500)
    private String successDefinition; // Что для вас успех?

    // === 2. ЛИЧНОСТЬ: ЧЕРТЫ ХАРАКТЕРА И ПРИНЦИПЫ ===

    @Column(name = "strengths", length = 500)
    private String strengths; // Ваши сильные стороны

    @Column(name = "growth_areas", length = 500)
    private String growthAreas; // Над чем вы работаете. Какие качества хотите развить?

    @Column(name = "valued_qualities_in_others", length = 500)
    private String valuedQualitiesInOthers; // Какие качества вы цените в людях

    @Column(name = "forgiveness_boundaries", length = 500)
    private String forgivenessBoundaries; // Что вы точно не потерпите в отношениях?

    @Column(name = "conflict_style", length = 500)
    private String conflictStyle; // Как вы ведете себя в конфликтах?

    @Column(name = "communication_formats", length = 500)
    private String communicationFormats; // Удобные форматы общения (сообщения/звонки/встречи)

    // === 3. ПОВСЕДНЕВНОСТЬ: РАБОТА, ОТДЫХ И ПРИВЫЧКИ ===

    @Column(name = "work_passion", length = 500)
    private String workPassion; // Что вас вдохновляет в работе (главном занятии)?

    @Column(name = "hobbies", length = 500)
    private String hobbies; // Любимые занятия

    @Column(name = "energy_sources", length = 500)
    private String energySources; // Источник энергии: что заряжает

    @Column(name = "energy_drains", length = 500)
    private String energyDrains; // Что вас истощает?

    @Column(name = "morning_ritual", length = 500)
    private String morningRitual; // Идеальное утро. Как начинается ваш лучший день?

    @Column(name = "weekend_ideal", length = 500)
    private String weekendIdeal; // Идеальные выходные

    @Column(name = "digital_life", length = 500)
    private String digitalLife; // Часто ли в телефоне/компьютере? Отдыхаете ли от гаджетов?

    // === 4. ВКУСЫ И ПРЕДПОЧТЕНИЯ: ЧТО МЕНЯ ВДОХНОВЛЯЕТ ===

    @Column(name = "cultural_taste", length = 500)
    private String culturalTaste; // Что вас вдохновляет (кино, музыка, книги)

    @Column(name = "food_preferences", length = 500)
    private String foodPreferences; // Отношение к еде. Любимая кухня, отношение к готовке

    @Column(name = "travel_style", length = 500)
    private String travelStyle; // Как вы любите отдыхать?

    @Column(name = "special_places", length = 500)
    private String specialPlaces; // Места, где вы чувствуете себя "в своей тарелке"

    @Column(name = "sensory_preferences", length = 500)
    private String sensoryPreferences; // Что радует ваши чувства? Любимые запахи, текстуры, звуки

    @Column(name = "favorite_flowers", length = 500)
    private String favoriteFlowers; // Любимые цветы - выводится для девушки

    // === 5. ЖИЗНЕННЫЙ ОПЫТ И ПОСТУПКИ ===

    @Column(name = "proudest_moment", length = 500)
    private String proudestMoment; // Момент, которым вы гордитесь

    @Column(name = "adventurous_act", length = 500)
    private String adventurousAct; // Самый смелый поступок

    @Column(name = "childhood_dream", length = 500)
    private String childhoodDream; // О чем вы мечтали в детстве

    @Column(name = "current_dream", length = 500)
    private String currentDream; // О чем мечтаете сейчас

    @Column(name = "happiness_definition", length = 500)
    private String happinessDefinition; // Из чего складывается ваше счастье

    @Column(name = "fears", length = 500)
    private String fears; // Чего вы боитесь или чего избегаете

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
    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version = 0;

}