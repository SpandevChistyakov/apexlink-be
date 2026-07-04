package com.spandev.dating.entity;

import com.spandev.dating.converter.*;
import com.spandev.dating.enums.*;
import com.spandev.dating.enums.AccessType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "users", schema = "v1")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_seq")
    @SequenceGenerator(name = "users_seq", sequenceName = "v1.users_seq", allocationSize = 1, schema = "v1")
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "phone_encrypted", columnDefinition = "BYTEA")
    private byte[] phoneEncrypted;

    @Column(name = "phone_iv", columnDefinition = "BYTEA")
    private byte[] phoneIv;

    @Column(name = "phone_hash", length = 64, unique = true)
    private String phoneHash;

    @Column(name = "uuid_id", nullable = false, unique = true)
    private UUID uuidId;

    @Column(name = "name", length = 50)
    private String name;

    @Column(name = "gender")
    @Convert(converter = GenderConverter.class)
    private Gender gender;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @OneToOne
    @JoinColumn(name = "main_city")
    private City mainCity;

    @Column(name = "email_encrypted", columnDefinition = "BYTEA")
    private byte[] emailEncrypted;

    @Column(name = "email_iv", columnDefinition = "BYTEA")
    private byte[] emailIv;

    @Column(name = "email_hash", length = 64, unique = true)
    private String emailHash;

    @Column(name = "password_hash", length = 256)
    private String passwordHash;

    @Column(name = "access_type", nullable = false)
    @Convert(converter = AccessTypeConverter.class)
    private AccessType accessType;

    @Column(name = "avatar", length = 64)
    private String avatar;

    @CreationTimestamp
    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant createdAt;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant deletedAt;

    @Column(name = "deletion_reason")
    @Convert(converter = DeletionReasonConverter.class)
    private DeletionReason deletionReason;

    @Column(name = "restricted_until", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant restrictedUntil;

    @Column(name = "anonymized_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant anonymizedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by")
    private User deletedBy;

    @Column(name = "profile_version")
    @ColumnDefault("1")
    private Integer profileVersion;

    @Column(name = "photo_access_version")
    @ColumnDefault("0")
    private Integer photoAccessVersion;

    @Column(name = "balance", nullable = false)
    private int balance;

    @Min(140)
    @Max(220)
    @Column(name = "height")
    private Integer height;

    @Column(name = "readiness_statuses", length = 64)
    @Convert(converter = ReadinessStatusesListConverter.class)
    private List<ReadinessStatuses> readinessStatuses;

    @Column(name = "readiness_statuses_set_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant readinessStatusesSetAt;

    @Column(name = "about_me", length = 1000)
    private String aboutMe;

    @Column(name = "about_partner", length = 1000)
    private String aboutPartner;

    @Min(18)
    @Max(99)
    @Column(name = "partner_age_from")
    private Integer partnerAgeFrom;

    @Min(18)
    @Max(99)
    @Column(name = "partner_age_to")
    private Integer partnerAgeTo;

    @Column(name = "goal")
    @Convert(converter = GoalConverter.class)
    private Goal goal;

    @Column(name = "languages", length = 512)
    @Convert(converter = LanguagesListConverter.class)
    private List<Languages> languages;

    @Column(name = "interests", length = 512)
    @Convert(converter = InterestsListConverter.class)
    private List<Interests> interests;

    @Column(name = "professions", length = 256)
    @Convert(converter = ProfessionsListConverter.class)
    private List<Professions> professions;

    @Column(name = "children")
    @Convert(converter = ChildrenConverter.class)
    private Children children;

    @Column(name = "smoking")
    @Convert(converter = SmokingConverter.class)
    private Smoking smoking;

    @Column(name = "alcohol")
    @Convert(converter = AlcoholConverter.class)
    private Alcohol alcohol;

    @Column(name = "pets")
    @Convert(converter = PetsConverter.class)
    private Pets pets;

    @Column(name = "premium", columnDefinition = "TIMESTAMP WITH TIME ZONE DEFAULT NOW()")
    private Instant premium;

    @Column(name = "last_active", nullable = false)
    private long lastActive;

    @Column(name = "hide_from_unregistered", nullable = false)
    private boolean hideFromUnregistered;

    @Column(name = "respect_my_age_range", nullable = false)
    private boolean respectMyAgeRange;

    @Column(name = "notify_messages", nullable = false)
    private boolean notifyMessages;

    @Column(name = "notify_guests", nullable = false)
    private boolean notifyGuests;

    @Column(name = "notify_gifts", nullable = false)
    private boolean notifyGifts;

    @Column(name = "incognito", nullable = false)
    private boolean incognito;

    @Column(name = "verified", nullable = false)
    private Boolean verified;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_city", schema = "v1",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "city_id")
    )
    private List<City> secondaryCities;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<UserPhoto> userPhotos;

    @OneToMany(mappedBy = "toUser", fetch = FetchType.LAZY)
    private List<Gift> gifts;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<VideoAnswer> videoAnswers;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_role", schema = "v1",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roleList;
}
