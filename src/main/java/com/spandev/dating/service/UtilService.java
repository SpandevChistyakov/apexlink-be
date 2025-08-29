package com.spandev.dating.service;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UuidCtl;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.UuidCtlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UtilService {

    private final UserRepository userRepository;

    private final UuidCtlRepository uuidCtlRepository;

    public UUID getUuid() {

        UUID uuid = null;

        boolean uuidExists = true;

        while (uuidExists) {

            uuid = UUID.randomUUID();
            Optional<UuidCtl> uuidCtl = uuidCtlRepository.findByUuid(uuid);

            if (uuidCtl.isEmpty()) {

                UuidCtl el = new UuidCtl().setUuid(uuid);
                uuidCtlRepository.save(el);

                uuidExists = false;
            }
        }

        return uuid;
    }

    public User fetchUser(Long userId) {

        Optional<User> mbUser = userRepository.findById(userId);

        return mbUser.orElse(null);
    }
}
