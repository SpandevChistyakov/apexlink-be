package com.spandev.dating.configuration;

import com.spandev.dating.entity.City;
import com.spandev.dating.entity.Role;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.enums.Gender;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.RoleService;
import com.spandev.dating.service.util.DataEncryptionService;
import com.spandev.dating.service.util.HmacUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.APP_USER;
import static com.spandev.dating.constant.Constants.SUPER_ADMIN;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SuperAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    private final PasswordEncoder encoder;

    private final DataEncryptionService encryptionService;

    private final HmacUtil emailHmacUtil;

    private final CityRepository cityRepository;

    private final RoleService roleService;

    @Value("${app.super-admin.email}")
    private String superAdminEmail;

    @Value("${app.super-admin.password}")
    private String superAdminPassword;

    @Value("${app.super-admin.phone}")
    private String superAdminPhone;

    @Override
    @Transactional
    public void run(String... args) {

        boolean superAdminExists = userRepository.existsByAccessType(AccessType.SUPER_ADMIN);

        if (superAdminExists) {
            log.info("Super admin already exists, skipping initialization");
            return;
        }

        if (superAdminPassword == null || superAdminPassword.isBlank()) {
            log.warn("Super admin password is not set in configuration. Skipping creation.");
            log.warn("Set 'app.super-admin.password' in application properties or vault");
            return;
        }

        byte[] phoneIv = encryptionService.generateIv();
        byte[] phoneEncrypted = encryptionService.encrypt(superAdminPhone, phoneIv);
        String phoneHash = emailHmacUtil.hmacForPhone(superAdminPhone);

        byte[] emailIv = encryptionService.generateIv();
        byte[] emailEncrypted = encryptionService.encrypt(superAdminEmail, emailIv);
        String emailHash = emailHmacUtil.hmacForEmail(superAdminEmail);

        LocalDate birthDate = LocalDate.parse("1978-01-22");

        City mainCity = cityRepository.findByName("Ростов-на-Дону");
        Role superAdminRole = roleService.findByRoleName(SUPER_ADMIN);

        User superAdmin = new User()
                .setPhoneEncrypted(phoneEncrypted)
                .setPhoneIv(phoneIv)
                .setPhoneHash(phoneHash)
                .setUuidId(UUID.randomUUID())
                .setName("Андрей")
                .setRoleList(List.of(superAdminRole))
                .setGender(Gender.MALE)
                .setBirthDate(birthDate)
                .setMainCity(mainCity)
                .setEmailEncrypted(emailEncrypted)
                .setEmailIv(emailIv)
                .setEmailHash(emailHash)
                .setPasswordHash(encoder.encode(superAdminPassword))
                .setAccessType(AccessType.SUPER_ADMIN)
                .setAvatar("default")
                .setReadinessStatuses(null)
                .setReadinessStatusesSetAt(null)
                .setLastActive(Instant.now().getEpochSecond())
                .setGoal(null)
                .setProfessions(null)
                .setLanguages(null)
                .setInterests(null)
                .setVerified(true)
                .setCreatedAt(Instant.now());

        userRepository.save(superAdmin);
        log.info("Super admin created successfully with email: {}", superAdminEmail);
    }
}