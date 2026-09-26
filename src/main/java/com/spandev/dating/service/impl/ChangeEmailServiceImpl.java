package com.spandev.dating.service.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.spandev.dating.dto.ChangeEmailRequestDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.EmailHolderType;
import com.spandev.dating.events.NewEmailEvent;
import com.spandev.dating.exception.email.*;
import com.spandev.dating.exception.security.PasswordNotCorrectException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import com.spandev.dating.repository.EmailRegistryRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.ChangeEmailService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.DataEncryptionService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.UtilService;
import com.spandev.dating.validator.iface.DataValidator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

import static com.spandev.dating.constant.Constants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangeEmailServiceImpl implements ChangeEmailService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final UtilService utilService;

    private final ChangeEmailRequestRepository changeEmailRequestRepository;

    private final UserCacheService userCacheService;

    private final ChangeCredentialsUtil changeCredentialsUtil;

    private final DataEncryptionService encryptionService;

    private final HmacUtil emailHmacUtil;

    private final EmailRegistryRepository emailRegistryRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final DataValidator dataValidator;

    @Value("${app.email-change-confirmation-code-ttl}")
    private int emailChangeConfirmationCodeTtl;

    @Value("${app.security.jwt.secret}")
    private String secretKey;

    @Override
    @Transactional
    public void processChangeEmailRequest(User currentUser, ChangeEmailRequestDto requestDto, HttpServletRequest httpServletRequest) {

        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));

        checkPassword(requestDto.getPass(), user.getPasswordHash());
        searchForActiveRequest(user);
        if (!dataValidator.validateEmail(requestDto.getNewEmail())) {

            log.error("Невалидный Email");
            throw new InvalidEmailException("Невалидный Email");
        }

        String randomNum = utilService.generateConfirmCode(CONFIRM_TOKEN_LENGTH);
        ChangeEmailRequest requestToSave = buildRequestEntity(user, requestDto, randomNum, httpServletRequest);
        requestToSave = changeEmailRequestRepository.save(requestToSave);

        // В emailRegistry устанавливаем expiresAt через 72 часа
        // При вводе кода подтверждения из письма, отправленного на новый email,
        // 15 минут, отведённые на ввод кода, проверяются по полю createdAt таблицы changeEmailRequest
        // 72 часа из emailRegistry используются для автоматической активации
        // email в джобе EmailChangeScheduler.java
        // Если запрос подтверждён через новый email, то при недоступности старого email
        // будет произведена автоматическая замена через 72 часа
        // Если запрос не подтверждён через новый email в течение 15 минут, то запрос
        // в changeEmailRequest получает статус completed=true, success=false,
        // а из emailRegistry соответствующая запись удаляется - EmailChangeRequestCleaner.java
        Optional<Long> optReserve = emailRegistryRepository.tryAcquire(
                emailHmacUtil.hmacForEmail(requestDto.getNewEmail()),
                EmailHolderType.CHANGE_REQUEST.getId(),
                requestToSave.getId(),
                Instant.now().plus(72, ChronoUnit.HOURS)
        );

        if (optReserve.isEmpty()) {

            log.warn("Email уже используется");
            throw new EmailAlreadyInUseException();
        }

        String email = getEmailDecrypted(requestToSave.getNewEmailEncrypted(), requestToSave.getNewEmailIv());
        eventPublisher.publishEvent(
                new NewEmailEvent()
                        .setEmail(email)
                        .setToken(randomNum)
                        .setType(CHANGE_EMAIL)
        );
    }

    private void checkPassword(String password, String encryptedPassword) {

        boolean passwordCorrect = passwordEncoder.matches(password, encryptedPassword);

        if (!passwordCorrect) {

            log.warn("Неверный пароль");
            throw new PasswordNotCorrectException("Проверьте введённые данные");
        }
    }

    private void searchForActiveRequest(User user) {

        Optional<ChangeEmailRequest> optChangeRequest =
                changeEmailRequestRepository.findFirstNotCompleteByUser(user.getUuidId());

        optChangeRequest.ifPresent(old -> {
            old.setCompleted(true).setSuccess(false);
            changeEmailRequestRepository.saveAndFlush(old);

            emailRegistryRepository.release(
                    old.getNewEmailHash(),
                    EmailHolderType.CHANGE_REQUEST.getId()
            );
        });
    }

    private ChangeEmailRequest buildRequestEntity(User user, ChangeEmailRequestDto requestDto, String randomNum, HttpServletRequest httpServletRequest) {

        String userAgent = utilService.getUserAgent(httpServletRequest);
        String ipAddress = utilService.getClientIp(httpServletRequest);

        byte[] newEmailIv = encryptionService.generateIv();
        byte[] newEmailEncrypted = encryptionService.encrypt(requestDto.getNewEmail(), newEmailIv);
        String newEmailHash = emailHmacUtil.hmacForEmail(requestDto.getNewEmail());

        byte[] oldEmailIv = user.getEmailIv();
        byte[] oldEmailEncrypted = user.getEmailEncrypted();
        String oldEmailHash = user.getEmailHash();

        return
                new ChangeEmailRequest()
                        .setUser(user)
                        .setNewEmailIv(newEmailIv)
                        .setNewEmailEncrypted(newEmailEncrypted)
                        .setNewEmailHash(newEmailHash)
                        .setOldEmailIv(oldEmailIv)
                        .setOldEmailEncrypted(oldEmailEncrypted)
                        .setOldEmailHash(oldEmailHash)
                        .setConfirmCode(randomNum)
                        .setCreatedAt(Instant.now())
                        .setAttemptsCnt(0)
                        .setUserAgent(userAgent)
                        .setIpAddress(ipAddress);
    }

    private String getEmailDecrypted(byte[] emailEncrypted, byte[] emailIv) {

        return encryptionService.decrypt(emailEncrypted, emailIv);
    }

    @Override
    @Transactional
    public void handleEmailChangeConfirmationCode(User currentUser, ChangeEmailRequestDto requestDto, HttpServletRequest httpRequest) {

        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));
        ChangeEmailRequest request = changeEmailRequestRepository.findFirstNotCompleteByUser(user.getUuidId())
                .orElseThrow(() -> new ChangeEmailRequestNotFoundException("Не могу найти запрос на изменение email от пользователя с UUID " + user.getUuidId()));
        int attemptsCnt = request.getAttemptsCnt();

        if (attemptsCnt >= 3) {

            changeCredentialsUtil.releaseEmail(request.getId(), ++attemptsCnt);
            throw new AttemptsCountExceededException("Превышено количество попыток ввода");
        }

        if (!String.valueOf(request.getConfirmCode()).equals(requestDto.getConfirmationCode())) {

            changeCredentialsUtil.saveAttemptsCnt(request.getId());
            throw new EmailChangeConfirmationCodeIncorrectException("Неверный код подтверждения");
        }

        if (request.getCreatedAt().plusSeconds(emailChangeConfirmationCodeTtl).isBefore(Instant.now())) {

            changeCredentialsUtil.releaseEmail(request.getId(), ++attemptsCnt);
            throw new EmailChangeConfirmationCodeExpiredException("Срок действия кода подтверждения истёк");
        }

        request
                .setCodeConfirmed(Instant.now())
                .setAttemptsCnt(++attemptsCnt);

        sendEmail(user, request);
    }

    private void sendEmail(User user, ChangeEmailRequest request) {

        String confirmToken = generateToken(user, request.getId(), request.getNewEmailHash(), request.getOldEmailHash(), "confirm");
        String cancelToken = generateToken(user, request.getId(), request.getNewEmailHash(), request.getOldEmailHash(), "cancel");
        String oldEmail = getEmailDecrypted(request.getOldEmailEncrypted(), request.getOldEmailIv());
        String newEmail = getEmailDecrypted(request.getNewEmailEncrypted(), request.getNewEmailIv());

        eventPublisher.publishEvent(
                new NewEmailEvent()
                        .setConfirmToken(confirmToken)
                        .setCancelToken(cancelToken)
                        .setOldEmail(oldEmail)
                        .setNewEmail(newEmail)
                        .setType(CHANGE_EMAIL_NOTIFICATION_TO_OLD_EMAIL)
        );
    }

    @Override
    @Transactional
    public ServerResponse<Void> handleCompleteChangeEmail(ChangeEmailRequestDto requestDto, HttpServletRequest httpRequest) {

        DecodedJWT decodedJWT;
        try {

            decodedJWT = JWT.require(Algorithm.HMAC256(secretKey))
                    .withIssuer("apexlink.ru")
                    .build()
                    .verify(requestDto.getChangeEmailToken());
        } catch (TokenExpiredException e) {

            throw new EmailChangeTokenExpiredException();
        }


        Long requestId = decodedJWT.getClaim("requestId").asLong();
        String oldEmailHash = decodedJWT.getClaim("oldEmailHash").asString();
        String subject = decodedJWT.getSubject();

        if (!"confirm".equals(subject) && !"cancel".equals(subject)) {

            throw new EmailChangeConfirmationTokenException("Неверный тип токена");
        }

        ChangeEmailRequest changeRequest = changeEmailRequestRepository.findById(requestId)
                .orElseThrow(() -> new ChangeEmailRequestNotFoundException("Не могу найти запрос на изменение email с ID " + requestId));

        // Защита от повторного клика
        if (changeRequest.isCompleted()) {
            log.warn("ChangeEmailRequest {} already completed (subject={})", requestId, subject);

            // Возвращаем тот же статус, что был при первом клике
            Status status = Boolean.TRUE.equals(changeRequest.getSuccess())
                    ? Status.EMAIL_CHANGED
                    : Status.EMAIL_CHANGE_CANCELED;
            return new ServerResponse<Void>().setStatus(status);
        }

        Status status;
        User user = userRepository.findByEmailHash(oldEmailHash).orElseThrow(
                () -> new UserNotFoundException("Не могу найти пользователя с EmailHash: " + oldEmailHash)
        );

        changeRequest
                .setCompleted(true);

        if (subject.equals("confirm")) {
            changeRequest
                    .setSuccess(true)
                    .setConfirmedFromOldMail(Instant.now());
            user
                    .setEmailIv(changeRequest.getNewEmailIv())
                    .setEmailEncrypted(changeRequest.getNewEmailEncrypted())
                    .setEmailHash(changeRequest.getNewEmailHash());
            emailRegistryRepository
                    .transferToUser(changeRequest.getNewEmailHash(), user.getId());
            emailRegistryRepository
                    .release(changeRequest.getOldEmailHash(), EmailHolderType.USER.getId());
            status = Status.EMAIL_CHANGED;
            userCacheService.evictProfileCache(user.getUuidId());
        } else {
            changeRequest
                    .setSuccess(false)
                    .setCanceledFromOldMail(Instant.now());
            emailRegistryRepository
                    .release(changeRequest.getNewEmailHash(), EmailHolderType.CHANGE_REQUEST.getId());
            status = Status.EMAIL_CHANGE_CANCELED;
        }

        return new ServerResponse<Void>().setStatus(status);
    }

    @Override
    @Transactional
    public void handleForceCompleteChangeEmail(User currentUser, HttpServletRequest httpRequest) {

        ChangeEmailRequest request = changeEmailRequestRepository.findFirstNotCompleteByUser(currentUser.getUuidId())
                .orElseThrow(() -> new ChangeEmailRequestNotFoundException("Не могу найти запрос на изменение email"));
        request
                .setCompleted(true)
                .setSuccess(false);
        emailRegistryRepository
                .release(request.getNewEmailHash(), EmailHolderType.CHANGE_REQUEST.getId());
    }

    public String generateToken(User user, Long requestId, String newEmailHash, String oldEmailHash, String type) {

        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        Instant now = Instant.now();
        Instant expiresAt = now.plus(3, ChronoUnit.DAYS);

        return JWT.create()
                .withSubject(type)
                .withClaim("requestId", requestId)
                .withClaim("userUuid", String.valueOf(user.getUuidId()))
                .withClaim("newEmailHash", newEmailHash)
                .withClaim("oldEmailHash", oldEmailHash)
                .withIssuer("apexlink.ru")
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiresAt))
                .sign(algorithm);
    }
}
