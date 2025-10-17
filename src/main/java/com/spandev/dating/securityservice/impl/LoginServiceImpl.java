package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.dto.security.TokenPairDto;
import com.spandev.dating.entity.User;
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

    @Override
    @Transactional
    public TokenPairDto login(CredentialsDto credentialsDto) {

        User user = new User();
        TokenPairDto tokenPairDto = new TokenPairDto();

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

    private void passwordValid(String pass, User user, TokenPairDto tokenPairDto) {

        boolean passwordMatches = encoder.matches(pass, user.getPass());

        if (!passwordMatches) {

            tokenPairDto.setErrorMessage(BAD_CREDENTIALS);
        }
    }

    private TokenPairDto buildTokenDto(User user) {

        String newAccessToken = utilService.createAccessToken(user);
        String newRefreshToken = utilService.createRefreshToken(user);

        return new TokenPairDto()
                .setUserId(user.getId())
                .setUserName(user.getName())
                .setAvatarDir(user.getAvatarDir())
                .setRefreshToken(newRefreshToken)
                .setAccessToken(newAccessToken);
    }
}
