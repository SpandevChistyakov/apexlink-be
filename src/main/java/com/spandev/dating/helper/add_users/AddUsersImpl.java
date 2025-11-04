package com.spandev.dating.helper.add_users;

import com.spandev.dating.entity.City;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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

    private final SaveUsers saveUsers;

    @Override
    public void add(Long cnt, Long city) {

        City c = cityRepository.findById(city).orElseThrow();
        List<City> cityList = new ArrayList<>();
        cityList.add(c);

        User us = userRepository.findTopByOrderByIdDesc().orElseGet(null);
        Long initId = us != null ? us.getId() : 0L;

        for (int i = 1; i <= cnt; i++) {

            int genderRandom = ThreadLocalRandom.current().nextInt(1, 100 + 1);

            String gender = genderRandom % 2 == 0 ? "f" : "m";
            int randomPremium = ThreadLocalRandom.current().nextInt(1, 100 + 1);

            LocalDate birthDate = birthDateUtil.getBirthDate();

            User u =
                    new User()
                            .setLogin("user" + (initId + i))
                            .setBalance(0)
                            .setGender(gender)
                            .setName(nameService.getName(gender))
                            .setEmail("__fake__@" + (initId + i) + ".ru")
                            .setCities(cityList)
                            .setPass(encoder.encode("ffffffff"))
                            .setLastActive(System.currentTimeMillis() / 1000)
                            .setActive(true)
                            .setAvatar("default")
                            .setVerified(false)
                            .setVip(randomPremium >= 80 ? LocalDateTime.now().plusDays(730) : LocalDateTime.now())
                            .setCreatedAt(LocalDateTime.now())
                            .setPremium(randomPremium >= 80 ? LocalDateTime.now().plusDays(730) : LocalDateTime.now())
                            .setBirthDate(birthDate)
                            .setStatus(statusUtil.getStatus(gender, birthDate, c.getName()));

            saveUsers.saveUser(u);

        }
    }

}
