package com.spandev.dating.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "restore_pass", schema = "v1")
public class RestorePass {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "RESTORE_PASS_SEQ")
    @SequenceGenerator(name = "RESTORE_PASS_SEQ", sequenceName = "v1.RESTORE_PASS_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Email
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "confirm_token", nullable = false)
    private Integer confirmToken;

    @Column(name = "time_mark", nullable = false)
    private Long timeMark;

    @Column(name = "email_exists", nullable = false)
    private Boolean emailExists;
}
