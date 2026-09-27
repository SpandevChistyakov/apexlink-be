package com.spandev.dating.service.impl;

import com.spandev.dating.entity.SoundNotificationSettings;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.SoundNotificationSettingsRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserRegistrationPersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserRegistrationPersistenceServiceImpl implements UserRegistrationPersistenceService {

    private final UserRepository userRepository;

    private final SoundNotificationSettingsRepository soundRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public User saveUserAndSettings(User user) {

        log.info("Хочу сохранить пользователя в базе. EmailHash: {}, UUID: {}",
                user.getEmailHash(), user.getUuidId());

        // 1. INSERT users — saveAndFlush, чтобы исключение вылетело ЗДЕСЬ
        User saved = userRepository.saveAndFlush(user);
        log.info("УСПЕШНО! Пользователя сохранил. ID: {}", saved.getId());

        // 2. INSERT sound_notification_settings
        soundRepository.saveAndFlush(
                new SoundNotificationSettings()
                        .setUser(saved)
                        .setNotifyChatMessages(false)
                        .setNotifyGuests(false)
                        .setNotifyGifts(false)
                        .setNotifySupport(false)
                        .setNotifySystem(false)
        );

        return saved;
    }
}