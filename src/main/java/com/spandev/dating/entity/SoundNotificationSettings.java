package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "sound_notification_settings", schema = "v1")
public class SoundNotificationSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sound_notification_settings_seq")
    @SequenceGenerator(name = "sound_notification_settings_seq", sequenceName = "v1.sound_notification_settings_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "notify_chat_messages", nullable = false)
    private boolean notifyChatMessages;

    @Column(name = "notify_guests", nullable = false)
    private boolean notifyGuests;

    @Column(name = "notify_gifts", nullable = false)
    private boolean notifyGifts;

    @Column(name = "notify_support", nullable = false)
    private boolean notifySupport;

    @Column(name = "notify_system", nullable = false)
    private boolean notifySystem;
}
