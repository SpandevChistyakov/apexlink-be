package com.spandev.dating.security;

import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository repository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String uuidId) throws UsernameNotFoundException {

        Optional<User> user = repository.findByUuidId(UUID.fromString(uuidId));

        if (user.isPresent()) {

            if (user.get().getDeletedAt() == null) {

                return new AppUserDetails(user.get());
            }

            log.error("ОШИБКА! Пользователь {} деактивирован", uuidId);
            throw new RuntimeException("ОШИБКА! Пользователь " + uuidId + " деактивирован");
        } else {

            log.error("ОШИБКА! Не могу найти пользователя с uuidId {}", uuidId);
            throw new UsernameNotFoundException("ОШИБКА! Не могу найти пользователя с uuidId " + uuidId);
        }
    }
}
