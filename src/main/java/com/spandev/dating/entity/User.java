package com.spandev.dating.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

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
    @SequenceGenerator(name = "USERS_SEQ", sequenceName = "v1.USERS_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "phone", unique = true)
    private String phone;

    @Column(name = "login", unique = true)
    private String login;

    @Column(name = "name", nullable = false)
    private String name;

    @Email
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "gender", nullable = false)
    private String gender;

    @Column(name = "avatar", nullable = false)
    private String avatar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city", nullable = false)
    private City city;

    @Column(name = "pass", nullable = false)
    private String pass;

    @Column(name = "last_active", nullable = false)
    private LocalDateTime lastActive;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "deactivated_at")
    private LocalDateTime deactivatedAt;

    @Column(name = "refresh_token")
    private String refreshToken;

    @Column(name = "token_expires")
    private LocalDateTime tokenExpires;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<UserPhoto> userPhotos;

    @OneToMany(mappedBy = "userLikes", fetch = FetchType.LAZY)
    private List<Likes> userLikes;

    @OneToMany(mappedBy = "userLiked", fetch = FetchType.LAZY)
    private List<Likes> userLiked;

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_role", schema = "v1",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roleList;
}
