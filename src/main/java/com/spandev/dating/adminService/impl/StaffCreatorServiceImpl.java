package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.StaffCreatorService;
import com.spandev.dating.dto.staffUser.StaffUserDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.Role;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.enums.Gender;
import com.spandev.dating.exception.CityNotFoundException;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.EmailService;
import com.spandev.dating.service.iface.RoleService;
import com.spandev.dating.service.util.DataEncryptionService;
import com.spandev.dating.service.util.EmailUtil;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.PasswordUtil;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.DEFAULT_AVATAR;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffCreatorServiceImpl implements StaffCreatorService {

    private final PersonalDataValidator dataValidator;

    private final CityRepository cityRepository;

    private final EmailUtil emailUtil;

    private final DataEncryptionService encryptionService;

    private final HmacUtil hmacUtil;

    private final PasswordUtil passwordUtil;

    private final PasswordEncoder encoder;

    private final RoleService roleService;

    private final UserRepository userRepository;

    private final EmailService emailService;

    @Override
    @Transactional
    public void createStaffUser(StaffUserDto userDto) {

        validateData(userDto);

        String password = passwordUtil.genPass();
        constructStaffUser(userDto, password);
        emailService.sendNewStaffUserEmail(userDto, password);

    }

    private void validateData(StaffUserDto userDto) {

        if (!dataValidator.validateBirthDate(userDto.getBirthDate()) ||
                !dataValidator.validateGender(userDto.getGender()) ||
                !dataValidator.validateName(userDto.getName())) {
            log.error("Проверьте введённые данные. BirthDate: {}, gender: {}, name: {}",
                    userDto.getBirthDate(), userDto.getGender(), userDto.getName());
            throw new IllegalStateException("Проверьте введённые данные. Дату рождения, пол, имя");
        }

        emailUtil.validateNewEmail(userDto.getEmail());
    }

    private void constructStaffUser(StaffUserDto userDto, String password) {

        City city = cityRepository.findById(userDto.getCityId()).orElseThrow(CityNotFoundException::new);

        byte[] emailIv = encryptionService.generateIv();
        byte[] emailEncrypted = encryptionService.encrypt(userDto.getEmail(), emailIv);
        String emailHash = hmacUtil.hmacForEmail(userDto.getEmail());

        byte[] phoneIv = encryptionService.generateIv();
        byte[] phoneEncrypted = encryptionService.encrypt(userDto.getPhone(), phoneIv);
        String phoneHash = hmacUtil.hmacForPhone(userDto.getPhone());

        Role role = roleService.findByRoleName(userDto.getRole());

        AccessType accessType = switch (role.getRoleName()) {
            case "ROLE_MODERATOR" -> AccessType.MODERATOR;
            case "ROLE_SUPPORT" -> AccessType.SUPPORT;
            case "ROLE_ADMIN" -> AccessType.ADMIN;
            default -> throw new IllegalArgumentException("Unknown role: " + role.getRoleName());
        };

        User staffUser = new User()
                .setPhoneEncrypted(phoneEncrypted)
                .setPhoneIv(phoneIv)
                .setPhoneHash(phoneHash)
                .setUuidId(UUID.randomUUID())
                .setName(userDto.getName())
                .setRoleList(List.of(role))
                .setGender(Gender.fromId(userDto.getGender()))
                .setBirthDate(userDto.getBirthDate())
                .setMainCity(city)
                .setEmailEncrypted(emailEncrypted)
                .setEmailIv(emailIv)
                .setEmailHash(emailHash)
                .setPasswordHash(encoder.encode(password))
                .setAccessType(accessType)
                .setAvatar(DEFAULT_AVATAR)
                .setReadinessStatuses(null)
                .setReadinessStatusesSetAt(null)
                .setLastActive(Instant.now().getEpochSecond())
                .setGoal(null)
                .setProfessions(null)
                .setLanguages(null)
                .setInterests(null)
                .setVerified(true)
                .setCreatedAt(Instant.now());

        userRepository.save(staffUser);
        log.info("Staff user created successfully");
    }
}
