package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.security.PasswordRestoreDto;
import com.spandev.dating.dto.security.RestorePassDto;
import com.spandev.dating.entity.RestorePass;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.RestorePassRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.securityservice.iface.PasswordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordServiceImpl implements PasswordService {

    private final UserRepository userRepository;

    private final RestorePassRepository restorePassRepository;

    private final PasswordEncoder encoder;

    @Override
    @Transactional
    public HttpStatus restorePass(RestorePassDto restorePassDto) {

        try {

            Optional<User> mbUser = userRepository.findByEmail(restorePassDto.getEmail());

            int randomNum = 10000 + (int) (Math.random() * 90000);

            RestorePass restorePass =
                    new RestorePass()
                            .setEmail(restorePassDto.getEmail())
                            .setConfirmToken(randomNum)
                            .setTimeMark(restorePassDto.getTimeMark())
                            .setEmailExists(mbUser.isPresent());

            restorePassRepository.save(restorePass);

            //TODO здесь отправляю письмо пользователю с токеном (randomNum)

            return HttpStatus.OK;
        } catch (DataAccessException e) {

            log.error("ОШИБКА! Не могу сохранить RestorePass, email: {}", restorePassDto.getEmail(), e);
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    @Override
    @Transactional
    public HttpStatus updatePass(PasswordRestoreDto restoreDto) {

        RestorePass restorePass = getRestorePass(restoreDto);

        if (restorePass != null && restorePass.getEmailExists()) {

            User user =
                    userRepository.findByEmail(restorePass.getEmail())
                            .orElseThrow(() -> new NoSuchElementException("Не могу найти пользователя с email " + restorePass.getEmail()));

            handleRestore(user);

            restorePassRepository.delete(restorePass);

            return HttpStatus.OK;
        }

        return HttpStatus.BAD_REQUEST;
    }

    @Override
    @Transactional
    public HttpStatus delFromRestorePass(RestorePassDto restorePassDto) {

        try {

            log.info("Хочу удалить запись из таблицы RestorePass по email: {} и timeMark: {}",
                    restorePassDto.getEmail(), restorePassDto.getTimeMark());

            restorePassRepository.deleteByEmailAndTimeMark(restorePassDto.getEmail(), restorePassDto.getTimeMark());

            log.info("УСПЕШНО! Если запись была, то она удалена");

        } catch (Exception e) {

            return HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return HttpStatus.OK;
    }

    private RestorePass getRestorePass(PasswordRestoreDto restoreDto) {

        String email = restoreDto.getEmail();
        int token = restoreDto.getToken();
        long timeMark = restoreDto.getTimeMark();

        log.info("Хочу получить RestorePass из базы. Email: {}, token: {}", email, token);

        Optional<RestorePass> mbRestorePass = restorePassRepository.findByEmailAndConfirmTokenAndTimeMark(email, token, timeMark);

        RestorePass restorePass = mbRestorePass.orElse(null);

        String logMsg = restorePass == null ? "Не могу найти RestorePass" : "УСПЕШНО! Получил RestorePass. ID: " + restorePass.getId();

        log.info(logMsg);

        return restorePass;
    }

    private void handleRestore(User user) {

        String newPass = genPass();

        log.info("Новый пароль {}", newPass);

        String passEncoded = encoder.encode(newPass);

        user.setPass(passEncoded);

        //TODO здесь отправляю письмо пользователю с новым паролем (newPass)
    }

    private String genPass() {

        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!%:?*()-_";
        SecureRandom random = new SecureRandom();

        StringBuilder sb = new StringBuilder(10);

        for (int i = 0; i < 10; i++) {
            int index = random.nextInt(chars.length());
            sb.append(chars.charAt(index));
        }

        return sb.toString();
    }
}
