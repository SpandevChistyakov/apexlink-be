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

    @Column(name = "hobbies", length = 500)
    private String hobbies; // Любимые занятия

    @Column(name = "weekend_ideal", length = 500)
    private String weekendIdeal; // Идеальные выходные

    @Column(name = "cultural_taste", length = 500)
    private String culturalTaste; // Что вас вдохновляет (кино, музыка, книги)

    @Column(name = "current_dream", length = 500)
    private String currentDream; // О чем мечтаете

    @Column(name = "work_passion", length = 500)
    private String workPassion; // Что вас вдохновляет в работе (главном занятии)?

    // === ГИПОТЕТИЧЕСКОЕ И ФИЛОСОФСКОЕ ===

    @Column(name = "chosen_superpower", length = 500)
    private String chosenSuperpower; // Сверхспособность

    @Column(name = "time_travel_destination", length = 500)
    private String timeTravelDestination; // Машина времени: пункт назначения

    @Column(name = "dream_dinner_guest", length = 500)
    private String dreamDinnerGuest; // Разговор с любым человеком, когда-либо жившим на земле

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