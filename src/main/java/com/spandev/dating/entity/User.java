package com.spandev.dating.entity;

import com.spandev.dating.converter.GoalsListConverter;
import com.spandev.dating.converter.InterestsListConverter;
import com.spandev.dating.converter.LanguagesListConverter;
import com.spandev.dating.converter.ProfessionsListConverter;
import com.spandev.dating.enums.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;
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

    @Column(name = "phone", unique = true)
    private String phone;

    @Column(name = "uuid_id", unique = true)
    private UUID uuidId;

    @Column(name = "balance", nullable = false)
    private int balance;

    @Column(name = "name", nullable = false)
    private String name;

    @Email
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "gender", nullable = false)
    private int gender;

    @Column(name = "avatar", nullable = false)
    private String avatar;

    @Column(name = "pass", nullable = false)
    private String pass;

    @Column(name = "last_active", nullable = false)
    private Long lastActive;

    @Column(name = "is_active", nullable = false)
    private boolean active;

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

    @Column(name = "status")
    private String status;

    @Column(name = "about_me")
    private String aboutMe;

    @Column(name = "about_partner")
    private String aboutPartner;

    @Column(name = "partner_age_from", nullable = false)
    private int partnerAgeFrom;

    @Column(name = "partner_age_to", nullable = false)
    private int partnerAgeTo;

    @Column(name = "goals")
    @Convert(converter = GoalsListConverter.class)
    private List<Goal> goals;

    @Column(name = "languages")
    @Convert(converter = LanguagesListConverter.class)
    private List<Languages> languages;

    @Column(name = "interests")
    @Convert(converter = InterestsListConverter.class)
    private List<Interests> interests;

    @Column(name = "professions")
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

    @Column(name = "premium", nullable = false)
    private LocalDateTime premium;

    @Column(name = "verified", nullable = false)
    private Boolean verified;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "deactivated_at")
    private LocalDateTime deactivatedAt;

    @Column(name = "refresh_token")
    private String refreshToken;

    @Column(name = "token_expires")
    private LocalDateTime tokenExpires;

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
