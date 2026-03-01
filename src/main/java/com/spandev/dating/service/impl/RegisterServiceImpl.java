package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.Role;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.Goal;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.repository.ReservedUserRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.EmailService;
import com.spandev.dating.service.iface.RegisterService;
import com.spandev.dating.service.iface.RoleService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.EmailCrypto;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.UtilService;
import com.spandev.dating.validator.iface.DataValidator;
import com.spandev.dating.validator.iface.NewUserValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;

import static com.spandev.dating.constant.Constants.CONFIRM_TOKEN_LENGTH;
import static com.spandev.dating.constant.Constants.SIMPLE_USER_ROLE;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegisterServiceImpl implements RegisterService {

    private final UserRepository userRepository;

    private final ReservedUserRepository reservedUserRepository;

    private final UserService userService;

    private final UserUtilService userUtilService;

    private final PasswordEncoder encoder;

    private final RoleService roleService;

    private final NewUserValidator newUserValidator;

    private final DataValidator dataValidator;

    private final EmailService emailService;

    private final EmailCrypto emailCrypto;

    private final HmacUtil emailHmacUtil;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final UtilService utilService;

    @Override
    @Transactional
    public HttpStatus createUser(ConfirmRegDto dto) {

        if (dataIsNotValid(dto)) {

            return HttpStatus.BAD_REQUEST;
        }

        String emailHash = emailHmacUtil.hmacForEmail(dto.getEmail());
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

        user = saveUser(user);
        applicationEventPublisher.publishEvent(new UserEvents.UserCreatedEvent(user.getId()));

        reservedUserRepository.delete(reservedUser);

        return HttpStatus.OK;
    }

    private boolean dataIsNotValid(ConfirmRegDto dto) {

        boolean emailIsNotValid = !dataValidator.validateEmail(dto.getEmail());
        boolean tokenIsNotValid = !dataValidator.validateReserveNewUserToken(dto.getToken());
        boolean timeMarkIsNotValid = !dataValidator.validateReserveNewUserTimeMark(dto.getTimeMark());

        return emailIsNotValid || tokenIsNotValid || timeMarkIsNotValid;
    }

    private void setRole(User user) {

        Role simpleUserRole = roleService.findByRoleName(SIMPLE_USER_ROLE);
        user.setRoleList(List.of(simpleUserRole));
    }

    private UserRegDto buildUserDto(ReservedUser reservedUser) {

        log.info("Хочу создать UserDto. На входе ReservedUser. ID: {}, EmailHash: {}, Token: {}",
                reservedUser.getId(), reservedUser.getEmailHash(), reservedUser.getConfirmToken());

        UserRegDto userRegDto =
                new UserRegDto()
                        .setGender(reservedUser.getGender())
                        .setUuidId(reservedUser.getUuidId())
                        .setName(reservedUser.getName())
                        .setBirthDate(reservedUser.getBirthDate())
                        .setPasswordHash(reservedUser.getPass())
                        .setGoal(reservedUser.getGoals().get(0).getId())
                        .setCityId(reservedUser.getCityId());

        log.info("УСПЕШНО! UserDto создал");

        return userRegDto;
    }

    private User buildUser(UserRegDto userRegDto) {

        return userUtilService.buildUser(userRegDto);
    }

    private User saveUser(User user) {

        log.info("Хочу сохранить пользователя в базе. EmailHash: {}, UUID: {}", user.getEmailHash(), user.getUuidId());

        user = userRepository.save(user);

        log.info("УСПЕШНО! Пользователя сохранил. ID: {}", user.getId());

        return user;
    }

    @Override
    @Transactional
    public ServerResponse<Status> reserveUser(UserRegDto userRegDto) {

        if (!newUserValidator.validateNewUserData(userRegDto)) {

            return new ServerResponse<Status>().setStatus(Status.DATA_VALIDATION_ERROR);
        }

        boolean reserveGranted = checkBeforeReserve(userRegDto);

        if (!reserveGranted) {

            return new ServerResponse<Status>().setStatus(Status.CONFLICT);
        }

        String pass = genPass();
        ReservedUser reservedUser = createReservedUser(userRegDto, pass);

        log.info("Хочу сохранить ReservedUser");

        reservedUser = reservedUserRepository.save(reservedUser);
        String email = emailCrypto.decrypt(reservedUser.getEmailEncrypted(), reservedUser.getEmailIv());
        emailService.sendNewUserEmail(email, reservedUser.getConfirmToken(), pass);

        log.info("УСПЕШНО! ReservedUser сохранил. ID: {}", reservedUser.getId());

        return new ServerResponse<Status>().setPayload(Status.SUCCESS).setStatus(Status.SUCCESS);
    }

    private boolean checkBeforeReserve(UserRegDto userRegDto) {

        log.info("Проверяю доступность email {} перед резервированием пользователя", userRegDto.getEmail());

        Optional<User> user = userService.findByEmail(userRegDto.getEmail());
        Optional<ReservedUser> reservedUser = findByReservedEmail(userRegDto.getEmail());

        String msg = user.isEmpty() && reservedUser.isEmpty() ? "Email доступен для регистрации" : "Email уже используется";

        log.info(msg);

        return user.isEmpty() && reservedUser.isEmpty();
    }

    private ReservedUser createReservedUser(UserRegDto userRegDto, String pass) {

        log.info("Хочу создать ReservedUser из DTO. Email: {}", userRegDto.getEmail());

        String randomNum = utilService.generateConfirmCode(CONFIRM_TOKEN_LENGTH);

        byte[] iv = emailCrypto.generateIv();
        byte[] emailEncrypted = emailCrypto.encrypt(userRegDto.getEmail(), iv);
        String emailHash = emailHmacUtil.hmacForEmail(userRegDto.getEmail());

        ReservedUser reservedUser =
                new ReservedUser()
                        .setUuidId(UUID.randomUUID())
                        .setGender(userRegDto.getGender())
                        .setName(userRegDto.getName())
                        .setBirthDate(userRegDto.getBirthDate())
                        .setPass(encoder.encode(pass))
                        .setGoals(Collections.singletonList(Goal.fromId(userRegDto.getGoal())))
                        .setCityId(userRegDto.getCityId())
                        .setEmailIv(iv)
                        .setEmailEncrypted(emailEncrypted)
                        .setEmailHash(emailHash)
                        .setTimeMark(userRegDto.getTimeMark())
                        .setConfirmToken(randomNum);

        log.info("УСПЕШНО! Создал ReservedUser");

        return reservedUser;
    }

    private String genPass() {

        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "!@#$%^&*";
        String allChars = upper + lower + digits + special;

        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        // Гарантируем минимум по одному символу каждого типа
        password.append(upper.charAt(random.nextInt(upper.length())));
        password.append(lower.charAt(random.nextInt(lower.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(special.charAt(random.nextInt(special.length())));

        // Добиваем до нужной длины
        for (int i = 4; i < 12; i++) { // 12 символов total
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // Перемешиваем символы
        return shuffleString(password.toString(), random);
    }

    private String shuffleString(String input, SecureRandom random) {

        char[] chars = input.toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }

    private Date getDate(String date) {

        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
        try {
            return sdf.parse(date);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @Transactional
    public HttpStatus deleteReservedUser(UserRegDto userRegDto) {

        try {

            String emailHash = emailHmacUtil.hmacForEmail(userRegDto.getEmail());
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

        Optional<ReservedUser> mbUser = reservedUserRepository.findByEmailHash(emailHmacUtil.hmacForEmail(email));

        String logMsg = mbUser.isEmpty() ? "УСПЕШНО! Email {} свободен!" : "ОШИБКА! Email {} занят";

        log.info(logMsg, email);

        return mbUser;
    }

}
