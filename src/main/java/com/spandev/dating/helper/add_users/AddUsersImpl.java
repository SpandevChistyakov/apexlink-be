package com.spandev.dating.helper.add_users;


import com.spandev.dating.entity.City;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
@RequiredArgsConstructor
public class AddUsersImpl implements AddUsers {

    private final NameUtil nameService;

    private final CityRepository cityRepository;

    private final PasswordEncoder encoder;

    private final BirthDateUtil birthDateUtil;

    private final UserRepository userRepository;

    private final StatusUtil statusUtil;

    @Override
    public void add(Long cnt, Long city) {

        City c = cityRepository.findById(city).orElseThrow();

        User us = userRepository.findTopByOrderByIdDesc().get();

        for (int i = 1; i <= cnt; i++) {

            int genderRandom = ThreadLocalRandom.current().nextInt(1, 100 + 1);

            String gender = genderRandom % 2 == 0 ? "f" : "m";
            int randomPremium = ThreadLocalRandom.current().nextInt(1, 100 + 1);

            LocalDate birthDate = birthDateUtil.getBirthDate();

            User u =
                    new User()
                            .setLogin("user" + (us.getId() + i))
                            .setBalance(0)
                            .setGender(gender)
                            .setName(nameService.getName(gender))
                            .setEmail("__fake__@" + (us.getId() + i) + ".ru")
                            .setCity(c)
                            .setPass(encoder.encode("ffffffff"))
                            .setLastActive(LocalDateTime.now())
                            .setActive(true)
                            .setAvatarDir("default")
                            .setCreatedAt(LocalDateTime.now())
                            .setPremium(randomPremium >= 80 ? LocalDateTime.now().plusDays(730) : LocalDateTime.now())
                            .setBirthDate(birthDate)
                            .setStatus(statusUtil.getStatus(gender, birthDate, c.getName()));

            saveUser(u);
        }
    }

    @Transactional
    public void saveUser(User u) {

        userRepository.save(u);
    }

}
