package com.spandev.dating.service.util;

import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserRightsService {

    private final UserRepository userRepository;

    /**
     * Проверка прав администратора/модератора с кэшированием в Redis
     * TTL: 5 минут (настроено в RedisConfig)
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "userRights", key = "#userUuid", unless = "#result == false")
    public boolean hasAdminRights(String userUuid) {

        log.info("Redis cache MISS - checking admin rights for user: {}", userUuid);

        try {
            User user = userRepository.findByUuidId(UUID.fromString(userUuid)).orElse(null);
            if (user == null) {
                log.warn("User not found: {}", userUuid);
                return false;
            }

            boolean hasRights = user.getAccessType().hasModeratorRights() ||
                    user.getAccessType().hasSupportRights();

            log.info("Admin rights for {}: {} (saved to Redis)", userUuid, hasRights);
            return hasRights;

        } catch (Exception e) {
            log.error("Error checking admin rights: {}", e.getMessage());
            return false;
        }
    }
}