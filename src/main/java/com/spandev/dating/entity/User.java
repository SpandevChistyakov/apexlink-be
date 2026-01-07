package com.spandev.dating.entity;

import com.spandev.dating.converter.*;
import com.spandev.dating.enums.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "USERS_SEQ")
    @SequenceGenerator(name = "USERS_SEQ", sequenceName = "v1.USERS_SEQ", allocationSize = 1, schema = "v1")
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "phone", unique = true, length = 64)
    private String phone;

    @Column(name = "uuid_id", unique = true)
    private UUID uuidId;

    @Column(name = "balance", nullable = false)
    private int balance;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Email
    @Column(name = "email", nullable = false, unique = true, length = 64)
    private String email;

    @Column(name = "gender", nullable = false)
    private int gender;

    @Column(name = "avatar", nullable = false, length = 64)
    private String avatar;

    @Column(name = "pass", nullable = false, length = 256)
    private String pass;

    @Column(name = "last_active", nullable = false)
    private Long lastActive;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @OneToOne
    @JoinColumn(name = "main_city")
    private City mainCity;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_city", schema = "v1",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "city_id")
    )
    private List<City> secondaryCities;

    @Column(name = "readiness_statuses", length = 64)
    @Convert(converter = ReadinessStatusesListConverter.class)
    private List<ReadinessStatuses> readinessStatuses;

    @Column(name = "readiness_statuses_set_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant readinessStatusesSetAt;

    @Column(name = "about_me", length = 1000)
    private String aboutMe;

    @Column(name = "about_partner", length = 1000)
    private String aboutPartner;

    @Column(name = "partner_age_from", nullable = false)
    private int partnerAgeFrom;

    @Column(name = "partner_age_to", nullable = false)
    private int partnerAgeTo;

    @Column(name = "goals", length = 64)
    @Convert(converter = GoalsListConverter.class)
    private List<Goal> goals;

    @Column(name = "languages", length = 512)
    @Convert(converter = LanguagesListConverter.class)
    private List<Languages> languages;

    @Column(name = "interests", length = 512)
    @Convert(converter = InterestsListConverter.class)
    private List<Interests> interests;

    @Column(name = "professions", length = 256)
    @Convert(converter = ProfessionsListConverter.class)
    private List<Professions> professions;

    @Column(name = "relations")
    @Convert(converter = RelationsConverter.class)
    private Relations relations;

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

    @Column(name = "premium", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant premium;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "incognito", nullable = false)
    private Boolean incognito;

    @Column(name = "verified", nullable = false)
    private Boolean verified;

    @Column(name = "hide_from_unregistered", nullable = false)
    private Boolean hideFromUnregistered;

    @Column(name = "hide_from_unverified", nullable = false)
    private Boolean hideFromUnverified;

    @Column(name = "respect_my_age_range", nullable = false)
    private Boolean respectMyAgeRange;

    @Column(name = "notify_messages", nullable = false)
    private Boolean notifyMessages;

    @Column(name = "notify_guests", nullable = false)
    private Boolean notifyGuests;

    @Column(name = "notify_likes", nullable = false)
    private Boolean notifyLikes;

    @Column(name = "notify_gifts", nullable = false)
    private Boolean notifyGifts;

    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant createdAt;

    @Column(name = "deactivated_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant deactivatedAt;

    @Column(name = "refresh_token", length = 1024)
    private String refreshToken;

    @Column(name = "token_expires", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant tokenExpires;

    @Column(name = "profile_version")
    private Integer profileVersion;

    @Column(name = "photo_access_version")
    private Integer photoAccessVersion;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<UserPhoto> userPhotos;

    @OneToMany(mappedBy = "userInit", fetch = FetchType.LAZY)
    private List<Likes> userLikesInit;

    @OneToMany(mappedBy = "userTarget", fetch = FetchType.LAZY)
    private List<Likes> userLikesTarget;

    @OneToOne(mappedBy = "user")
    private AutoPortrait autoPortrait;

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
