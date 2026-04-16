package com.spandev.dating.scheduler.util;

import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class UserScheduledUpdateService {

    private final UserRepository userRepository;

    public void updateLastActive(Map<UUID, Long> usersMap) {

        Set<UUID> userUuids = usersMap.keySet();
        List<User> users = userRepository.findByUuidIdIn(userUuids);

        users.forEach(user ->
                user.setLastActive(usersMap.get(user.getUuidId()))
        );

        userRepository.saveAll(users);

        log.info("Обновлено {} пользователей", users.size());
    }
}
