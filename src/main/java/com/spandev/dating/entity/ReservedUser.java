package com.spandev.dating.entity;

import com.spandev.dating.enumConverter.GoalsListConverter;
import com.spandev.dating.enums.Goal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "reserved_users", schema = "v1")
public class ReservedUser {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "RESERVED_USERS_SEQ")
    @SequenceGenerator(name = "RESERVED_USERS_SEQ", sequenceName = "v1.RESERVED_USERS_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "uuid_id", nullable = false, unique = true)
    private UUID uuidId;

    @Column(name = "gender", nullable = false)
    private int gender;

    @Column(name = "name", nullable = false, length = 64)
    private String name;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "pass", nullable = false, length = 256)
    private String pass;

    @Column(name = "goals", length = 32)
    @Convert(converter = GoalsListConverter.class)
    private List<Goal> goals;

    @Column(name = "city_id", nullable = false)
    private Long cityId;

    @Column(name = "email_encrypted", columnDefinition = "BYTEA")
    private byte[] emailEncrypted;

    @Column(name = "email_iv", columnDefinition = "BYTEA")
    private byte[] emailIv;

    @Column(name = "email_hash", length = 64, unique = true)
    private String emailHash;

    @Column(name = "time_mark", nullable = false)
    private Long timeMark;

    @Column(name = "confirm_token", length = 6, nullable = false)
    private String confirmToken;
}
