package com.spandev.dating.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

    @Column(name = "login", unique = true)
    private String login;

    @Column(name = "balance", nullable = false)
    private int balance;

    @Column(name = "name", nullable = false)
    private String name;

    @Email
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "gender", nullable = false)
    private String gender;

    @Column(name = "avatar_dir", nullable = false)
    private String avatarDir;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city")
    private City city;

    @Column(name = "pass", nullable = false)
    private String pass;

    @Column(name = "last_active", nullable = false)
    private LocalDateTime lastActive;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "status")
    private String status;

    @Column(name = "about_me")
    private String aboutMe;

    @Column(name = "about_partner")
    private String aboutPartner;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "languages", columnDefinition = "jsonb")
    private List<String> languages;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "goals", columnDefinition = "jsonb")
    private List<String> goals;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "sports", columnDefinition = "jsonb")
    private List<String> sports;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "na_tele", columnDefinition = "jsonb")
    private List<String> naTele;

    @Column(name = "relations")
    private String relations;

    @Column(name = "children")
    private String children;

    @Column(name = "education")
    private String education;

    @Column(name = "finance")
    private String finance;

    @Column(name = "smoking")
    private String smoking;

    @Column(name = "alcohol")
    private String alcohol;

    @Column(name = "zodiac")
    private String zodiac;

    @Column(name = "eyes")
    private String eyes;

    @Column(name = "hair")
    private String hair;

    @Column(name = "pets")
    private String pets;

    @Column(name = "house")
    private String house;

    @Column(name = "college")
    private String college;

    @Column(name = "year_of_issue")
    private Integer yearOfIssue;

    @Column(name = "activity")
    private String activity;

    @Column(name = "job_title")
    private String job_title;

    @Column(name = "auto")
    private Boolean auto;

    @Column(name = "weight")
    private Integer weight;

    @Column(name = "height")
    private Integer height;

    @Column(name = "verified", nullable = false)
    private boolean verified;

    @Column(name = "premium", nullable = false)
    private LocalDateTime premium;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "deactivated_at")
    private LocalDateTime deactivatedAt;

    @Column(name = "refresh_token")
    private String refreshToken;

    @Column(name = "token_expires")
    private LocalDateTime tokenExpires;

    @Column(name = "fake")
    private Boolean fake;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<UserPhoto> userPhotos;

    @OneToMany(mappedBy = "userInit", fetch = FetchType.LAZY)
    private List<Likes> userInit;

    @OneToMany(mappedBy = "userTarget", fetch = FetchType.LAZY)
    private List<Likes> userTarget;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private AutoPortrait autoPortrait;

    @OneToMany(mappedBy = "toUser", fetch = FetchType.LAZY)
    private List<Gift> gifts;

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_role", schema = "v1",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roleList;
}
