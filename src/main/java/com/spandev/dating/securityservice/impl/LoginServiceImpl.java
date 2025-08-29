package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.dto.security.TokenPairDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.securityservice.iface.LoginService;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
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

    @Override
    @Transactional
    public TokenPairDto login(CredentialsDto credentialsDto) {

        User user = new User();
        TokenPairDto tokenPairDto = new TokenPairDto();

        try {

            user = utilService.fetchUser(credentialsDto.getLogin());
            tokenPairDto = buildTokenDto(user);
        } catch (Exception e) {

            tokenPairDto.setErrorMessage(BAD_CREDENTIALS);
        }

        passwordValid(credentialsDto.getPass(), user, tokenPairDto);

        return tokenPairDto;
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
