package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.securityservice.iface.LoginService;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.spandev.dating.constant.Constants.BAD_CREDENTIALS;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoginServiceImpl implements LoginService {

    private final PasswordEncoder encoder;

    private final SecurityUtilService utilService;

    private final DataValidator dataValidator;

    private final UserRepository userRepository;

    @Override
    @Transactional
    public AuthResponse login(CredentialsDto credentialsDto) {

        User user = new User();
        AuthResponse tokenPairDto = new AuthResponse();

        try {

            dataValid(credentialsDto);
            user = utilService.fetchUser(credentialsDto.getLoginOrMail());
            tokenPairDto = buildTokenDto(user);
        } catch (Exception e) {

            tokenPairDto.setErrorMessage(BAD_CREDENTIALS);
        }

        passwordValid(credentialsDto.getPass(), user, tokenPairDto);

        return tokenPairDto;
    }

    @Override
    @Transactional
    public void deleteRefreshToken(Long userId) {

        User u = userRepository.findById(userId).orElseThrow();
        u.setRefreshToken(null);
    }

    private void dataValid(CredentialsDto credentialsDto) {

        if (credentialsDto.getLoginOrMail().contains("@")) {

            if (!dataValidator.validateEmail(credentialsDto.getLoginOrMail())) {

                log.warn("Невалидный E-mail: {}", credentialsDto.getLoginOrMail());
                throw new IllegalArgumentException("Невалидный E-mail");
            }
        } else {

            if (!dataValidator.validateLogin(credentialsDto.getLoginOrMail())) {

                log.warn("Невалидный login: {}", credentialsDto.getLoginOrMail());
                throw new IllegalArgumentException("Невалидный login");
            }
        }

        if (!dataValidator.validatePass(credentialsDto.getPass())) {

            log.warn("Невалидный пароль");
            throw new IllegalArgumentException("Невалидный пароль");
        }
    }

    private void passwordValid(String pass, User user, AuthResponse tokenPairDto) {

        boolean passwordMatches = encoder.matches(pass, user.getPass());

        if (!passwordMatches) {

            tokenPairDto.setErrorMessage(BAD_CREDENTIALS);
        }
    }

    private AuthResponse buildTokenDto(User user) {

        String newAccessToken = utilService.createAccessToken(user);
        String newRefreshToken = utilService.createRefreshToken(user);

        return new AuthResponse()
                .setUserId(user.getId())
                .setUserName(user.getName())
                .setAvatarDir(user.getAvatar())
                .setRefreshToken(newRefreshToken)
                .setAccessToken(newAccessToken);
    }
}
