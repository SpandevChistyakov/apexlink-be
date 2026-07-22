package com.spandev.dating.entity;

import com.spandev.dating.converter.GenderConverter;
import com.spandev.dating.converter.GoalConverter;
import com.spandev.dating.enums.Gender;
import com.spandev.dating.enums.Goal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Запись создаётся при регистрации пользователя
 * При подтверждении регистрации через почту запись удаляется
 * Доступность почты проверяется в том числе и в этой таблице
 */
@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "reserved_users", schema = "v1")
public class ReservedUser {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "reserved_users_seq")
    @SequenceGenerator(name = "reserved_users_seq", sequenceName = "v1.reserved_users_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "uuid_id", nullable = false, unique = true)
    private UUID uuidId;

    @Column(name = "gender", nullable = false)
    @Convert(converter = GenderConverter.class)
    private Gender gender;

    @Column(name = "name", nullable = false, length = 64)
    private String name;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "pass", nullable = false, length = 256)
    private String pass;

    @Column(name = "goal")
    @Convert(converter = GoalConverter.class)
    private Goal goal;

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
