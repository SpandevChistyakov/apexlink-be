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

@Slf4j
@Component
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository repository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<User> user = repository.findByLogin(username);

        if (user.isPresent()) {

            if (user.get().isActive()) {

                return new AppUserDetails(user.get());
            }

            log.error("ОШИБКА! Пользователь {} деактивирован", username);
            throw new RuntimeException("ОШИБКА! Пользователь " + username + " деактивирован");
        } else {

            log.error("ОШИБКА! Не могу найти пользователя с логином {}", username);
            throw new UsernameNotFoundException("ОШИБКА! Не могу найти пользователя с логином " + username);
        }
    }
}
