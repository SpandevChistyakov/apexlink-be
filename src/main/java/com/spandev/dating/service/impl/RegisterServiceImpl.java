package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.UserDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.ReservedUserRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.RegisterService;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegisterServiceImpl implements RegisterService {

    private final UserRepository userRepository;

    private final ReservedUserRepository reservedUserRepository;

    private final UserService userService;

    private final UserUtilService utilService;

    private final PasswordEncoder encoder;

    private final CityRepository cityRepository;

    @Override
    @Transactional
    public HttpStatus createUser(ConfirmRegDto dto) {

        Optional<ReservedUser> mbReservedUser = reservedUserRepository.findByEmailAndTimeMark(dto.getEmail(), dto.getTimeMark());

        if (mbReservedUser.isEmpty() || mbReservedUser.get().getConfirmToken() != dto.getToken()) {

            return HttpStatus.BAD_REQUEST;
        }

        ReservedUser reservedUser = mbReservedUser.get();

        UserDto userDto = buildUserDto(reservedUser);

        reservedUserRepository.delete(reservedUser);

        User user = buildUser(userDto);

        saveUser(user);

        return HttpStatus.OK;
    }

    private UserDto buildUserDto(ReservedUser reservedUser) {

        log.info("Хочу создать UserDto. На входе ReservedUser. ID: {}, Email: {}, Token: {}",
                reservedUser.getId(), reservedUser.getEmail(), reservedUser.getConfirmToken());

        UserDto userDto =
                new UserDto()
                        .setGender(reservedUser.getGender())
                        .setName(reservedUser.getName())
                        .setBirthDate(String.valueOf(reservedUser.getBirthDate()))
                        .setEmail(reservedUser.getEmail())
                        .setPass(reservedUser.getPass())
                        .setGoal(reservedUser.getGoal())
                        .setCityId(reservedUser.getCityId())
                        .setEmail(reservedUser.getEmail());

        log.info("УСПЕШНО! UserDto создал");

        return userDto;
    }

    private User buildUser(UserDto userDto) {

        User user = utilService.buildUser(userDto);
        user.setAvatar("static/user-photos/default_ava_f.png");

        City c = fetchCity(userDto.getCityId());
        user.setCity(c);

        String login = buildLogin(user.getName());
        user.setLogin(login);

        return user;
    }

    private City fetchCity(Long cityId) {

        log.info("Хочу получить данные о городе по ID {}", cityId);

        City c = cityRepository.findById(cityId).orElseThrow();

        log.info("УСПЕШНО! Данные получил. {}, {}", c.getName(), c.getArea());

        return c;
    }

    private String buildLogin(String name) {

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

            int initSalt = 1111;

            while (mbUser.isPresent()) {

                mbUser = userRepository.findByLogin(login + ++initSalt);
            }

            log.info("Возвращаю логин {}", login + initSalt);

            return login + initSalt;
        }
    }


    private void saveUser(User user) {

        log.info("Хочу сохранить пользователя в базе. Login: {}, email: {}", user.getLogin(), user.getEmail());

        user = userRepository.save(user);

        log.info("УСПЕШНО! Пользователя сохранил. ID: {}", user.getId());
    }

    @Override
    @Transactional
    public HttpStatus reserveUser(UserDto userDto) {

        boolean reserveGranted = checkBeforeReserve(userDto);

        if (!reserveGranted) {

            return HttpStatus.CONFLICT;
        }

        ReservedUser reservedUser = createReservedUser(userDto);

        log.info("Хочу сохранить ReservedUser");

        reservedUser = reservedUserRepository.save(reservedUser);

        log.info("УСПЕШНО! ReservedUser сохранил. ID: {}", reservedUser.getId());

        return HttpStatus.OK;
    }

    private boolean checkBeforeReserve(UserDto userDto) {

        log.info("Проверяю доступность email {} перед резервированием пользователя", userDto.getEmail());

        Optional<User> user = userService.findByEmail(userDto.getEmail());
        Optional<ReservedUser> reservedUser = findByReservedEmail(userDto.getEmail());

        String msg = user.isEmpty() && reservedUser.isEmpty() ? "Email доступен для регистрации" : "Email уже используется";

        log.info(msg);

        return user.isEmpty() && reservedUser.isEmpty();
    }

    private ReservedUser createReservedUser(UserDto userDto) {

        log.info("Хочу создать ReservedUser из DTO. Email: {}", userDto.getEmail());

        int randomNum = 10000 + (int) (Math.random() * 90000);

        ReservedUser reservedUser =
                new ReservedUser()
                        .setGender(userDto.getGender())
                        .setName(userDto.getName())
                        .setBirthDate(getDate(userDto.getBirthDate()))
                        .setPass(encoder.encode(userDto.getPass()))
                        .setGoal(userDto.getGoal())
                        .setCityId(userDto.getCityId())
                        .setEmail(userDto.getEmail())
                        .setTimeMark(userDto.getTimeMark())
                        .setConfirmToken(randomNum);

        log.info("УСПЕШНО! Создал ReservedUser");

        return reservedUser;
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
    public HttpStatus deleteReservedUser(UserDto userDto) {

        try {

            reservedUserRepository.deleteByEmailAndTimeMark(userDto.getEmail(), userDto.getTimeMark());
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
