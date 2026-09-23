package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.Role;
import com.spandev.dating.entity.SoundNotificationSettings;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.Gender;
import com.spandev.dating.enums.Goal;
import com.spandev.dating.repository.ReservedUserRepository;
import com.spandev.dating.repository.SoundNotificationSettingsRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.EmailService;
import com.spandev.dating.service.iface.RegisterService;
import com.spandev.dating.service.iface.RoleService;
import com.spandev.dating.service.util.*;
import com.spandev.dating.validator.iface.DataValidator;
import com.spandev.dating.validator.iface.NewUserValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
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

    private final EmailService emailService;

    private final DataEncryptionService encryptionService;

    private final HmacUtil hmacUtil;

    private final UserUtil util;

    private final UtilService utilService;

    private final PasswordUtil passwordUtil;

    @Override
    @Transactional
    public HttpStatus createUser(ConfirmRegDto dto) {

        if (dataIsNotValid(dto)) {

            return HttpStatus.BAD_REQUEST;
        }

        String emailHash = hmacUtil.hmacForEmail(dto.getEmail());
        Optional<ReservedUser> optUser = reservedUserRepository.findByEmailHashAndTimeMark(emailHash, dto.getTimeMark());

        String token = optUser.map(ReservedUser::getConfirmToken).orElse(null);
        if (token == null || !token.equals(dto.getToken())) {

            return HttpStatus.BAD_REQUEST;
        }

        ReservedUser reservedUser = optUser.get();

        UserRegDto userRegDto = buildUserDto(reservedUser);

        User user = buildUser(userRegDto);
        setRole(user);
        user
                .setEmailIv(reservedUser.getEmailIv())
                .setEmailEncrypted(reservedUser.getEmailEncrypted())
                .setEmailHash(reservedUser.getEmailHash())
                .setLastActive(Instant.now().getEpochSecond());

        User newUser = saveUser(user);
        saveInitialSoundSettings(newUser);
        reservedUserRepository.delete(reservedUser);

        return HttpStatus.OK;
    }

    private boolean dataIsNotValid(ConfirmRegDto dto) {

        boolean emailIsNotValid = !dataValidator.validateEmail(dto.getEmail());
        boolean tokenIsNotValid = !dataValidator.validateReserveNewUserToken(dto.getToken());
        boolean timeMarkIsNotValid = !dataValidator.validateReserveNewUserTimeMark(dto.getTimeMark());

        return emailIsNotValid || tokenIsNotValid || timeMarkIsNotValid;
    }

    private UserRegDto buildUserDto(ReservedUser reservedUser) {

        log.info("Хочу создать UserDto. На входе ReservedUser. ID: {}, EmailHash: {}, Token: {}",
                reservedUser.getId(), reservedUser.getEmailHash(), reservedUser.getConfirmToken());

        UserRegDto userRegDto =
                new UserRegDto()
                        .setGender(reservedUser.getGender().getId())
                        .setUuidId(reservedUser.getUuidId())
                        .setName(reservedUser.getName())
                        .setBirthDate(reservedUser.getBirthDate())
                        .setPasswordHash(reservedUser.getPass())
                        .setGoal(reservedUser.getGoal().getId())
                        .setCityId(reservedUser.getCityId());

        log.info("УСПЕШНО! UserDto создал");

        return userRegDto;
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

            return new ServerResponse<String>().setStatus(Status.DATA_VALIDATION_ERROR);
        }

        boolean reserveGranted = checkBeforeReserve(userRegDto);

        if (!reserveGranted) {

            return new ServerResponse<String>().setStatus(Status.CONFLICT);
        }

        String pass = passwordUtil.genPass();
        ReservedUser reservedUser = createReservedUser(userRegDto, pass);

        log.info("Хочу сохранить ReservedUser");

        reservedUser = reservedUserRepository.save(reservedUser);
        String email = encryptionService.decrypt(reservedUser.getEmailEncrypted(), reservedUser.getEmailIv());

        String confirmToken = reservedUser.getConfirmToken();
        emailService.sendNewUserEmail(email, confirmToken, pass);

        log.info("УСПЕШНО! ReservedUser сохранил. ID: {}", reservedUser.getId());

        // для нагрузочного тестирования jmeter отдаю токен подтверждения
        String payload = userRegDto.getEmail().endsWith("@test.jmeter") ? confirmToken : "";
        return new ServerResponse<String>().setPayload(payload).setStatus(Status.SUCCESS);
    }

    private boolean checkBeforeReserve(UserRegDto userRegDto) {

        log.info("Проверяю доступность email {} перед резервированием пользователя", userRegDto.getEmail());

        Optional<User> user = util.findByEmail(userRegDto.getEmail());
        Optional<ReservedUser> reservedUser = findByReservedEmail(userRegDto.getEmail());

        String msg = user.isEmpty() && reservedUser.isEmpty() ? "Email доступен для регистрации" : "Email уже используется";

        log.info(msg);

        return user.isEmpty() && reservedUser.isEmpty();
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
                        .setTimeMark(userRegDto.getTimeMark())
                        .setConfirmToken(randomNum);

        log.info("УСПЕШНО! Создал ReservedUser");

        return reservedUser;
    }

    @Override
    @Transactional
    public HttpStatus deleteReservedUser(UserRegDto userRegDto) {

        try {

            String emailHash = hmacUtil.hmacForEmail(userRegDto.getEmail());
            reservedUserRepository.deleteByEmailHashAndTimeMark(emailHash, userRegDto.getTimeMark());
            return HttpStatus.OK;
        } catch (DataAccessException e) {

            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReservedUser> findByReservedEmail(String email) {

        log.info("Хочу получить данные из таблицы зарезервированных пользователей по email {}", email);

        Optional<ReservedUser> mbUser = reservedUserRepository.findByEmailHash(hmacUtil.hmacForEmail(email));

        String logMsg = mbUser.isEmpty() ? "УСПЕШНО! Email {} свободен!" : "ОШИБКА! Email {} занят";

        log.info(logMsg, email);

        return mbUser;
    }

}
