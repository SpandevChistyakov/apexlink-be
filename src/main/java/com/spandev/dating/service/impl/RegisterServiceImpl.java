package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.*;
import com.spandev.dating.enums.EmailHolderType;
import com.spandev.dating.enums.Gender;
import com.spandev.dating.enums.Goal;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.email.EmailAlreadyInUseException;
import com.spandev.dating.exception.email.InvalidEmailException;
import com.spandev.dating.exception.registration.*;
import com.spandev.dating.repository.EmailRegistryRepository;
import com.spandev.dating.repository.ReservedUserRepository;
import com.spandev.dating.repository.SoundNotificationSettingsRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.RegisterService;
import com.spandev.dating.service.iface.RoleService;
import com.spandev.dating.service.util.*;
import com.spandev.dating.validator.iface.DataValidator;
import com.spandev.dating.validator.iface.NewUserValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.APP_USER;
import static com.spandev.dating.constant.Constants.CONFIRM_TOKEN_LENGTH;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegisterServiceImpl implements RegisterService {

    private final UserRepository userRepository;

    private final ReservedUserRepository reservedUserRepository;

    private final UserUtilService userUtilService;

    private final SoundNotificationSettingsRepository soundRepository;

    private final PasswordEncoder encoder;

    private final RoleService roleService;

    private final NewUserValidator newUserValidator;

    private final DataValidator dataValidator;

    private final DataEncryptionService encryptionService;

    private final HmacUtil hmacUtil;

    private final UtilService utilService;

    private final PasswordUtil passwordUtil;

    private final EmailRegistryRepository emailRegistryRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.confirmation-code-ttl}")
    private int confirmationCodeTtl;

    @Override
    @Transactional
    public void createUser(ConfirmRegDto dto) {

        validateData(dto);

        String emailHash = hmacUtil.hmacForEmail(dto.getEmail());
        Optional<ReservedUser> optUser = reservedUserRepository.findByEmailHash(emailHash);

        if (optUser.isEmpty()) {
            log.warn("ReservedUser не найден для email");
            throw new ReservationNotFoundException("ReservedUser не найден для email");
        }

        ReservedUser reservedUser = optUser.get();
        if (!Objects.equals(reservedUser.getConfirmToken(), dto.getToken())) {
            log.warn("Неверный токен подтверждения");
            throw new IncorrectConfirmationCodeException("Неверный токен подтверждения");
        }

        Optional<EmailRegistry> optRegistry = emailRegistryRepository
                .findByEmailHashAndHolderTypeAndHolderId(
                        emailHash,
                        EmailHolderType.RESERVED,
                        reservedUser.getId()
                );

        if (optRegistry.isEmpty()) {
            log.warn("Запись о зарезервированном email не найдена");
            throw new EmailRegistryEntryNotFoundException("Запись о зарезервированном email не найдена");
        }

        EmailRegistry emailRegistry = optRegistry.get();
        if (emailRegistry.getExpiresAt() == null || emailRegistry.getExpiresAt().isBefore(Instant.now())) {
            log.warn("Код подтверждения просрочен");
            throw new ReservationExpiredException("Код подтверждения просрочен");
        }

        try {
            UserRegDto userRegDto = buildUserDto(reservedUser);
            User user = buildUser(userRegDto);
            setRole(user);
            user
                    .setEmailIv(reservedUser.getEmailIv())
                    .setEmailEncrypted(reservedUser.getEmailEncrypted())
                    .setEmailHash(reservedUser.getEmailHash())
                    .setLastActive(Instant.now().getEpochSecond());

            User newUser = saveUser(user);

            emailRegistry
                    .setHolderId(newUser.getId())
                    .setHolderType(EmailHolderType.USER)
                    .setExpiresAt(null);

            saveInitialSoundSettings(newUser);
            reservedUserRepository.delete(reservedUser);

        } catch (DataIntegrityViolationException e) {
            log.warn("Race condition на confirm для emailHash: {}", emailHash);
            throw new EmailAlreadyInUseException("Email уже зарегистрирован");
        }
    }

    private void validateData(ConfirmRegDto dto) {

        if (!dataValidator.validateEmail(dto.getEmail())) {
            log.warn("Невалидный email");
            throw new InvalidEmailException("Невалидный email");
        }

        if (!dataValidator.validateReserveNewUserToken(dto.getToken())) {
            log.warn("Невалидный токен подтверждения");
            throw new InvalidConfirmationCodeException("Невалидный токен подтверждения");
        }
    }

    private UserRegDto buildUserDto(ReservedUser reservedUser) {

        log.info("Хочу создать UserDto. На входе ReservedUser. ID: {}, EmailHash: {}, Token: {}",
                reservedUser.getId(), reservedUser.getEmailHash(), reservedUser.getConfirmToken());

        return new UserRegDto()
                .setGender(reservedUser.getGender().getId())
                .setUuidId(reservedUser.getUuidId())
                .setName(reservedUser.getName())
                .setBirthDate(reservedUser.getBirthDate())
                .setPasswordHash(reservedUser.getPass())
                .setGoal(reservedUser.getGoal().getId())
                .setCityId(reservedUser.getCityId());
    }

    private User buildUser(UserRegDto userRegDto) {

        return userUtilService.buildUser(userRegDto);
    }

    private void setRole(User user) {

        Role simpleUserRole = roleService.findByRoleName(APP_USER);
        user.setRoleList(List.of(simpleUserRole));
    }

    private User saveUser(User user) {

        log.info("Хочу сохранить пользователя в базе. EmailHash: {}, UUID: {}", user.getEmailHash(), user.getUuidId());
        User saved = userRepository.save(user);
        log.info("УСПЕШНО! Пользователя сохранил");

        return saved;
    }

    private void saveInitialSoundSettings(User newUser) {

        soundRepository.save(
                new SoundNotificationSettings()
                        .setUser(newUser)
                        .setNotifyChatMessages(false)
                        .setNotifyGuests(false)
                        .setNotifyGifts(false)
                        .setNotifySupport(false)
                        .setNotifySystem(false)
        );
    }

    @Override
    @Transactional
    public ServerResponse<String> reserveUser(UserRegDto userRegDto) {

        if (!newUserValidator.validateNewUserData(userRegDto)) {

            log.debug("Ошибка валидации данных");
            throw new DataValidationException();
        }

        String emailHash = hmacUtil.hmacForEmail(userRegDto.getEmail());
        Optional<Long> optAcquired = emailRegistryRepository.tryAcquire(
                emailHash,
                EmailHolderType.RESERVED.getId(),
                null,
                Instant.now().plus(confirmationCodeTtl, ChronoUnit.SECONDS)
        );

        if (optAcquired.isEmpty()) {

            log.debug("Email уже зарегистрирован");
            throw new EmailAlreadyInUseException("Email уже зарегистрирован");
        }

        String pass = passwordUtil.genPass();
        ReservedUser reservedUser = createReservedUser(userRegDto, pass);

        reservedUser = reservedUserRepository.save(reservedUser);
        emailRegistryRepository.updateHolderId(
                emailHash,
                EmailHolderType.RESERVED.getId(),
                reservedUser.getId()
        );

        String email = encryptionService.decrypt(reservedUser.getEmailEncrypted(), reservedUser.getEmailIv());

        String confirmToken = reservedUser.getConfirmToken();
        eventPublisher.publishEvent(new UserEvents.NewUserReserve(email, confirmToken, pass));

        log.info("УСПЕШНО! ReservedUser сохранил. ID: {}", reservedUser.getId());

        // для нагрузочного тестирования jmeter отдаю токен подтверждения
        String payload = userRegDto.getEmail().endsWith("@test.jmeter") ? confirmToken : "";
        return new ServerResponse<String>().setPayload(payload).setStatus(Status.SUCCESS);
    }

    private ReservedUser createReservedUser(UserRegDto userRegDto, String pass) {

        log.info("Хочу создать ReservedUser из DTO. Email: {}", userRegDto.getEmail());

        String randomNum = utilService.generateConfirmCode(CONFIRM_TOKEN_LENGTH);

        byte[] iv = encryptionService.generateIv();
        byte[] emailEncrypted = encryptionService.encrypt(userRegDto.getEmail(), iv);
        String emailHash = hmacUtil.hmacForEmail(userRegDto.getEmail());

        ReservedUser reservedUser =
                new ReservedUser()
                        .setUuidId(UUID.randomUUID())
                        .setGender(Gender.fromId(userRegDto.getGender()))
                        .setName(userRegDto.getName())
                        .setBirthDate(userRegDto.getBirthDate())
                        .setPass(encoder.encode(pass))
                        .setGoal(Goal.fromId(userRegDto.getGoal()))
                        .setCityId(userRegDto.getCityId())
                        .setEmailIv(iv)
                        .setEmailEncrypted(emailEncrypted)
                        .setEmailHash(emailHash)
                        .setConfirmToken(randomNum);

        log.info("УСПЕШНО! Создал ReservedUser");

        return reservedUser;
    }

    @Override
    @Transactional
    public void deleteReservedUser(UserRegDto userRegDto) {

        try {

            String emailHash = hmacUtil.hmacForEmail(userRegDto.getEmail());
            emailRegistryRepository.deleteByEmailHashAndHolderType(emailHash, EmailHolderType.RESERVED);
            reservedUserRepository.deleteByEmailHash(emailHash);
        } catch (Exception e) {

            log.error("Ошибка при удалении зарезервинованного пользователя. {}", e.getMessage());
            throw new RuntimeException();
        }
    }

}
