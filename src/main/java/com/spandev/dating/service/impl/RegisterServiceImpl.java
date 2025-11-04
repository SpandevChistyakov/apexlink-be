package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.Role;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.repository.ReservedUserRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.EmailService;
import com.spandev.dating.service.iface.RegisterService;
import com.spandev.dating.service.iface.RoleService;
import com.spandev.dating.service.iface.UserService;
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
import java.util.*;

import static com.spandev.dating.constant.Constants.SIMPLE_USER_ROLE;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegisterServiceImpl implements RegisterService {

    private final UserRepository userRepository;

    private final ReservedUserRepository reservedUserRepository;

    private final UserService userService;

    private final UserUtilService utilService;

    private final PasswordEncoder encoder;

    private final RoleService roleService;

    private final NewUserValidator newUserValidator;

    private final DataValidator dataValidator;

    private final EmailService emailService;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    @Transactional
    public HttpStatus createUser(ConfirmRegDto dto) {

        if (dataIsNotValid(dto)) {

            return HttpStatus.BAD_REQUEST;
        }

        Optional<ReservedUser> mbReservedUser = reservedUserRepository.findByEmailAndTimeMark(dto.getEmail(), dto.getTimeMark());

        if (mbReservedUser.isEmpty() || mbReservedUser.get().getConfirmToken() != dto.getToken()) {

            return HttpStatus.BAD_REQUEST;
        }

        ReservedUser reservedUser = mbReservedUser.get();

        UserRegDto userRegDto = buildUserDto(reservedUser);

        reservedUserRepository.delete(reservedUser);

        User user = buildUser(userRegDto);

        setRole(user);
        user.setBalance(0);

        user = saveUser(user);
        applicationEventPublisher.publishEvent(new UserEvents.UserCreatedEvent(user.getId()));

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

        log.info("Хочу создать UserDto. На входе ReservedUser. ID: {}, Email: {}, Token: {}",
                reservedUser.getId(), reservedUser.getEmail(), reservedUser.getConfirmToken());

        UserRegDto userRegDto =
                new UserRegDto()
                        .setGender(reservedUser.getGender())
                        .setLogin(reservedUser.getLogin())
                        .setName(reservedUser.getName())
                        .setBirthDate(reservedUser.getBirthDate().toString().substring(0, 10))
                        .setEmail(reservedUser.getEmail())
                        .setPass(reservedUser.getPass())
                        .setGoal(reservedUser.getGoal())
                        .setCityId(reservedUser.getCityId())
                        .setEmail(reservedUser.getEmail());

        log.info("УСПЕШНО! UserDto создал");

        return userRegDto;
    }

    private User buildUser(UserRegDto userRegDto) {

        return utilService.buildUser(userRegDto);
    }

    private String buildLogin(String nameValue) {

        String name = nameValue.split(" ")[0];

        Map<String, String> abcMap = getAbcMap();
        StringBuilder sb = new StringBuilder();

        for (Character c : name.toCharArray()) {

            for (Map.Entry<String, String> e : abcMap.entrySet()) {

                if (e.getKey().equals(c.toString())) {

                    sb.append(e.getValue());
                    break;
                }
            }
        }

        return checkAndCorrectLogin(sb.toString().toLowerCase());
    }

    private String checkAndCorrectLogin(String login) {

        log.info("Хочу проверить логин на доступность. {}", login);

        Optional<User> mbUser = userRepository.findByLogin(login);

        log.info(mbUser.isEmpty() ? "Логин свободен" : "Логин занят. Создаю новый");

        if (mbUser.isEmpty()) {

            return login;
        } else {

            int salt = 1111;

            while (mbUser.isPresent()) {

                mbUser = userRepository.findByLogin(login + ++salt);
            }

            log.info("Возвращаю логин {}", login + salt);

            return login + salt;
        }
    }

    private User saveUser(User user) {

        log.info("Хочу сохранить пользователя в базе. Login: {}, email: {}", user.getLogin(), user.getEmail());

        user = userRepository.save(user);

        log.info("УСПЕШНО! Пользователя сохранил. ID: {}", user.getId());

        return user;
    }

    @Override
    @Transactional
    public HttpStatus reserveUser(UserRegDto userRegDto) {

        if (!newUserValidator.validateNewUserData(userRegDto)) {

            return HttpStatus.BAD_REQUEST;
        }

        boolean reserveGranted = checkBeforeReserve(userRegDto);

        if (!reserveGranted) {

            return HttpStatus.CONFLICT;
        }

        String pass = genPass();
        ReservedUser reservedUser = createReservedUser(userRegDto, pass);

        log.info("Хочу сохранить ReservedUser");

        reservedUser = reservedUserRepository.save(reservedUser);
        emailService.sendNewUserEmail(reservedUser.getEmail(), reservedUser.getConfirmToken(), reservedUser.getLogin(), pass);

        log.info("УСПЕШНО! ReservedUser сохранил. ID: {}", reservedUser.getId());

        return HttpStatus.OK;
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

        int randomNum = 10000 + (int) (Math.random() * 90000);

        ReservedUser reservedUser =
                new ReservedUser()
                        .setLogin(buildLogin(userRegDto.getName()))
                        .setGender(userRegDto.getGender())
                        .setName(userRegDto.getName())
                        .setBirthDate(getDate(userRegDto.getBirthDate()))
                        .setPass(encoder.encode(pass))
                        .setGoal(userRegDto.getGoal())
                        .setCityId(userRegDto.getCityId())
                        .setEmail(userRegDto.getEmail())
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

            reservedUserRepository.deleteByEmailAndTimeMark(userRegDto.getEmail(), userRegDto.getTimeMark());
            return HttpStatus.OK;
        } catch (DataAccessException e) {

            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReservedUser> findByReservedEmail(String email) {

        log.info("Хочу получить данные из таблицы зарезервированных пользователей по email {}", email);

        Optional<ReservedUser> mbUser = reservedUserRepository.findByEmail(email);

        String logMsg = mbUser.isEmpty() ? "УСПЕШНО! Email {} свободен!" : "ОШИБКА! Email {} занят";

        log.info(logMsg, email);

        return mbUser;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {

        log.info("Хочу получить пользователя из базы по email {}", email);

        Optional<User> mbUser = userRepository.findByEmail(email);

        String logMsg =
                mbUser.map(user -> "УСПЕШНО! Пользователя получил. ID: " + user.getId())
                        .orElseGet(() -> "ОШИБКА! Не могу найти пользователя с email " + email);

        log.info(logMsg);

        return mbUser;
    }

    private Map<String, String> getAbcMap() {

        Map<String, String> abcMap = new HashMap<>();
        abcMap.put("А", "A");
        abcMap.put("Б", "B");
        abcMap.put("В", "V");
        abcMap.put("Г", "G");
        abcMap.put("Д", "D");
        abcMap.put("Е", "E");
        abcMap.put("Ё", "E");
        abcMap.put("Ж", "Zh");
        abcMap.put("З", "Z");
        abcMap.put("И", "I");
        abcMap.put("Й", "I");
        abcMap.put("К", "K");
        abcMap.put("Л", "L");
        abcMap.put("М", "M");
        abcMap.put("Н", "N");
        abcMap.put("О", "O");
        abcMap.put("П", "P");
        abcMap.put("Р", "R");
        abcMap.put("С", "S");
        abcMap.put("Т", "T");
        abcMap.put("У", "U");
        abcMap.put("Ф", "F");
        abcMap.put("Х", "Kh");
        abcMap.put("Ц", "Ts");
        abcMap.put("Ч", "Ch");
        abcMap.put("Ш", "Sh");
        abcMap.put("Щ", "Sch");
        abcMap.put("Ъ", "");
        abcMap.put("Ы", "I");
        abcMap.put("Ь", "");
        abcMap.put("Э", "E");
        abcMap.put("Ю", "Yu");
        abcMap.put("Я", "Ya");
        abcMap.put("а", "a");
        abcMap.put("б", "b");
        abcMap.put("в", "v");
        abcMap.put("г", "g");
        abcMap.put("д", "d");
        abcMap.put("е", "e");
        abcMap.put("ё", "e");
        abcMap.put("ж", "zh");
        abcMap.put("з", "z");
        abcMap.put("и", "i");
        abcMap.put("й", "i");
        abcMap.put("к", "k");
        abcMap.put("л", "l");
        abcMap.put("м", "m");
        abcMap.put("н", "n");
        abcMap.put("о", "o");
        abcMap.put("п", "p");
        abcMap.put("р", "r");
        abcMap.put("с", "s");
        abcMap.put("т", "t");
        abcMap.put("у", "u");
        abcMap.put("ф", "f");
        abcMap.put("х", "h");
        abcMap.put("ц", "ts");
        abcMap.put("ч", "ch");
        abcMap.put("ш", "sh");
        abcMap.put("щ", "sch");
        abcMap.put("ъ", "");
        abcMap.put("ы", "i");
        abcMap.put("ь", "");
        abcMap.put("э", "e");
        abcMap.put("ю", "yu");
        abcMap.put("я", "ya");
        abcMap.put("A", "A");
        abcMap.put("B", "B");
        abcMap.put("C", "C");
        abcMap.put("D", "D");
        abcMap.put("E", "E");
        abcMap.put("F", "F");
        abcMap.put("G", "G");
        abcMap.put("H", "H");
        abcMap.put("I", "I");
        abcMap.put("J", "J");
        abcMap.put("K", "K");
        abcMap.put("L", "L");
        abcMap.put("M", "M");
        abcMap.put("N", "N");
        abcMap.put("O", "O");
        abcMap.put("P", "P");
        abcMap.put("Q", "Q");
        abcMap.put("R", "R");
        abcMap.put("S", "S");
        abcMap.put("T", "T");
        abcMap.put("U", "U");
        abcMap.put("V", "V");
        abcMap.put("W", "W");
        abcMap.put("X", "X");
        abcMap.put("Y", "Y");
        abcMap.put("Z", "Z");
        abcMap.put("a", "a");
        abcMap.put("b", "b");
        abcMap.put("c", "c");
        abcMap.put("d", "d");
        abcMap.put("e", "e");
        abcMap.put("f", "f");
        abcMap.put("g", "g");
        abcMap.put("h", "h");
        abcMap.put("i", "i");
        abcMap.put("j", "j");
        abcMap.put("k", "k");
        abcMap.put("l", "l");
        abcMap.put("m", "m");
        abcMap.put("n", "n");
        abcMap.put("o", "o");
        abcMap.put("p", "p");
        abcMap.put("q", "q");
        abcMap.put("r", "r");
        abcMap.put("s", "s");
        abcMap.put("t", "t");
        abcMap.put("u", "u");
        abcMap.put("v", "v");
        abcMap.put("w", "w");
        abcMap.put("x", "x");
        abcMap.put("y", "y");
        abcMap.put("z", "z");

        return abcMap;
    }
}
