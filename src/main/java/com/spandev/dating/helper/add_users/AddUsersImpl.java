package com.spandev.dating.helper.add_users;

import com.spandev.dating.entity.City;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.Gender;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.util.DataEncryptionService;
import com.spandev.dating.service.util.HmacUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static com.spandev.dating.constant.Constants.DEFAULT_AVATAR;

@Service
@Slf4j
@RequiredArgsConstructor
public class AddUsersImpl implements AddUsers {

    private final NameUtil nameService;

    private final CityRepository cityRepository;

    private final PasswordEncoder encoder;

    private final BirthDateUtil birthDateUtil;

    private final UserRepository userRepository;

    private final HmacUtil emailHmacUtil;

    private final DataEncryptionService emailCrypto;

    private final SaveUsers saveUsers;

    @Override
    public void add(Long cnt, Long city) {

        City userCity = cityRepository.findById(city).orElseThrow();

        User us = userRepository.findTopByOrderByIdDesc().orElseThrow();
        long initId = us.getId();

        for (int i = 1; i <= cnt; i++) {

            int genderRandom = ThreadLocalRandom.current().nextInt(1, 100 + 1);

            int gender = genderRandom % 2 == 0 ? 2 : 1;
            int randomPremium = ThreadLocalRandom.current().nextInt(1, 100 + 1);

            LocalDate birthDate = birthDateUtil.getBirthDate();

            byte[] iv = emailCrypto.generateIv();
            byte[] emailEncrypted = emailCrypto.encrypt("__fake__@" + (initId + i) + ".ru", iv);
            String emailHash = emailHmacUtil.hmacForEmail("__fake__@" + (initId + i) + ".ru");

            User u =
                    new User()
                            .setUuidId(UUID.randomUUID())
                            .setBalance(0)
                            .setGender(Gender.fromId(gender))
                            .setName(nameService.getName(gender))
                            .setEmailEncrypted(emailEncrypted)
                            .setEmailIv(iv)
                            .setEmailHash(emailHash)
                            .setMainCity(userCity)
                            .setPasswordHash(encoder.encode("ffffffff"))
                            .setAvatar(DEFAULT_AVATAR)
                            .setCreatedAt(Instant.now())
                            .setHideFromUnregistered(false)
                            .setRespectMyAgeRange(false)
                            .setNotifyMessages(false)
                            .setNotifyGuests(false)
                            .setNotifyLikes(false)
                            .setNotifyGifts(true)
                            .setIncognito(false)
                            .setPremium(randomPremium >= 80 ? Instant.now().plus(730, ChronoUnit.DAYS) : Instant.now())
                            .setBirthDate(birthDate);
//                            .setStatus(statusUtil.getStatus(gender, birthDate, userCity.getName()));

            saveUsers.saveUser(u);

        }
    }

}
