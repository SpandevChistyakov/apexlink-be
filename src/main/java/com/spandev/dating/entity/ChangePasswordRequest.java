package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.Check;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "change_password_request", schema = "v1")
@Check(constraints =
        "(completed = false AND success IS NULL) OR " +
                "(completed = true AND success IS NOT NULL)")
public class ChangePasswordRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "change_password_request_seq")
    @SequenceGenerator(name = "change_password_request_seq", sequenceName = "v1.change_password_request_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "new_password", length = 64)
    private String newPassword;

    @Column(name = "confirmed")
    private Instant confirmed;

    @Column(name = "canceled")
    private Instant canceled;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    @Column(name = "success")
    private Boolean success;

}
