package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;

public interface UserRegistrationPersistenceService {

    /**
     * Сохраняет пользователя и начальные настройки звука в отдельной транзакции.
     * <p>
     * Используется REQUIRES_NEW, чтобы при DataIntegrityViolationException
     * (race condition на confirm) откатывалась только эта транзакция,
     * а не вся родительская.
     */
    User saveUserAndSettings(User user);
}