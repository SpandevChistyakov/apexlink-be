package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "gifts", schema = "v1")
public class Gift {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "GIFTS_SEQ")
    @SequenceGenerator(name = "GIFTS_SEQ", sequenceName = "v1.GIFTS_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_user", nullable = false)
    private User toUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_user", nullable = false)
    private User fromUser;

    @Column(name = "gift_id", nullable = false)
    private Integer giftId;

    @Column(name = "message", length = 128)
    private String message;

    @Column(name = "private_gift", nullable = false)
    private boolean privateGift;

    @Column(name = "anonym", nullable = false)
    private boolean anonym;

    @Column(name = "msg_seen", nullable = false)
    private boolean msgSeen;

    @Column(name = "anonym_to_all", nullable = false)
    private boolean anonymToAll;

    @Column(name = "gifted_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant giftedAt;
}
