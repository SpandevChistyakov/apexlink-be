package com.spandev.dating.service.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.spandev.dating.dto.ChangeEmailRequestDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.exception.email.*;
import com.spandev.dating.exception.security.PasswordNotCorrectException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import com.spandev.dating.repository.EmailAvailabilityRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.EmailCrypto;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.UtilService;
import com.spandev.dating.service.iface.ChangeEmailService;
import com.spandev.dating.service.iface.EmailService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.validator.iface.DataValidator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangeEmailServiceImpl implements ChangeEmailService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final DataValidator dataValidator;

    private final UtilService utilService;

    private final ChangeEmailRequestRepository changeEmailRequestRepository;

    private final EmailService emailService;

    private final UserCacheService userCacheService;

    private final EmailAvailabilityRepository emailAvailabilityRepository;

    private final ChangeCredentialsUtil changeCredentialsUtil;

    private final EmailCrypto emailCrypto;

    private final RedisTemplate<String, String> redisTemplate;

    private static final String REDIS_KEY_PREFIX = "email_change_expiry:";

    @Value("${app.confirmation-code-ttl}")
    private int confirmationCodeTtl;

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    @Override
    @Transactional
    public ServerResponse<Void> processChangeEmailRequest(User currentUser, ChangeEmailRequestDto requestDto, HttpServletRequest httpServletRequest) {

        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));

        checkPassword(requestDto.getPass(), user.getPass());
        validateNewEmail(requestDto.getNewEmail());
        searchForActiveRequest(user);

        int randomNum = utilService.generateConfirmCode();
        ChangeEmailRequest requestToSave = buildRequestEntity(user, requestDto, randomNum, httpServletRequest);
        requestToSave = changeEmailRequestRepository.save(requestToSave);
        addToCache(requestToSave);
        emailService.sendChangeEmailRequest(getEmailDecrypted(user.getEmailEncrypted(), user.getEmailIv()), randomNum);
        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    private void checkPassword(String password, String encryptedPassword) {

        boolean passwordCorrect = passwordEncoder.matches(password, encryptedPassword);

        if (!passwordCorrect) {

            log.warn("Неверный пароль");
            throw new PasswordNotCorrectException("Проверьте введённые данные");
        }
    }

    private void validateNewEmail(String newEmail) {

        if (emailAvailabilityRepository.isEmailInUse(newEmail)) {

            throw new EmailAlreadyInUseException("Email уже используется");
        }

        if (!dataValidator.validateEmail(newEmail)) {

            log.error("Невалидный Email");
            throw new InvalidEmailException("Невалидный Email");
        }
    }

    private void searchForActiveRequest(User user) {

        Optional<ChangeEmailRequest> optChangeRequest = changeEmailRequestRepository.findFirstNotCompleteByUser(user.getId());

        if (optChangeRequest.isPresent()) {

            log.warn("Попытка создать запрос на изменение email пользователем {}. " +
                    "Отказ! Есть активный запрос, id: {}", user.getUuidId(), optChangeRequest.get().getId());
            throw new ChangeEmailRequestExistsException("ОШИБКА! У пользователя есть незавершенный запрос на изменение email." +
                    "Пользователь: " + user.getUuidId());
        }
    }

    private ChangeEmailRequest buildRequestEntity(User user, ChangeEmailRequestDto requestDto, int randomNum, HttpServletRequest httpServletRequest) {

        String userAgent = utilService.getUserAgent(httpServletRequest);
        String ipAddress = utilService.getClientIp(httpServletRequest);

        byte[] newEmailIv = emailCrypto.generateIv();
        byte[] newEmailEncrypted = emailCrypto.encrypt(requestDto.getNewEmail(), newEmailIv);
        String newEmailHash = emailCrypto.hmac(requestDto.getNewEmail());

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

    private void addToCache(ChangeEmailRequest request) {

        long expiryTimestamp = request.getCreatedAt().plus(72, ChronoUnit.HOURS).toEpochMilli() / 1000;
        String redisKey = REDIS_KEY_PREFIX + request.getId();
        redisTemplate.opsForValue().set(redisKey, String.valueOf(expiryTimestamp));
        redisTemplate.expire(redisKey, 73, TimeUnit.HOURS);
    }

    private String getEmailDecrypted(byte[] emailEncrypted, byte[] emailIv) {

        return emailCrypto.decrypt(emailEncrypted, emailIv);
    }

    @Override
    @Transactional
    public ServerResponse<Void> handleEmailChangeConfirmationCode(User currentUser, ChangeEmailRequestDto requestDto, HttpServletRequest httpRequest) {

        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));
        ChangeEmailRequest request = changeEmailRequestRepository.findFirstNotCompleteByUser(user.getId())
                .orElseThrow(() -> new ChangeEmailRequestNotFoundException("Не могу найти запрос на изменение email от пользователя с UUID " + user.getUuidId()));
        int attemptsCnt = request.getAttemptsCnt();

        if (!String.valueOf(request.getConfirmCode()).equals(requestDto.getConfirmationCode())) {

            changeCredentialsUtil.saveAttemptsCnt(request);

            throw new EmailChangeConfirmationCodeIncorrectException("Неверный код подтверждения");
        }

        if (request.getCreatedAt().plusSeconds(confirmationCodeTtl).isBefore(Instant.now())) {

            request
                    .setAttemptsCnt(++attemptsCnt)
                    .setCompleted(true)
                    .setSuccess(false);
            throw new EmailChangeConfirmationCodeExpiredException("Срок действия кода истёк");
        }

        String confirmToken = generateToken(user, request.getId(), request.getNewEmailHash(), request.getOldEmailHash(), "confirm");
        String cancelToken = generateToken(user, request.getId(), request.getNewEmailHash(), request.getOldEmailHash(), "cancel");

        emailService.sendChangeEmailNotificationToOldMail(
                user,
                confirmToken,
                cancelToken,
                getEmailDecrypted(request.getNewEmailEncrypted(), request.getNewEmailIv()),
                getEmailDecrypted(request.getOldEmailEncrypted(), request.getOldEmailIv())
        );
        request
                .setCodeConfirmed(Instant.now())
                .setAttemptsCnt(++attemptsCnt);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public ServerResponse<Void> handleCompleteChangeEmail(ChangeEmailRequestDto requestDto, HttpServletRequest httpRequest) {

        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(secretKey))
                .withIssuer("apexlink.ru")
                .build()
                .verify(requestDto.getChangeEmailToken());

        Long requestId = decodedJWT.getClaim("requestId").asLong();
        String newEmailHash = decodedJWT.getClaim("newEmailHash").asString();
        String oldEmailHash = decodedJWT.getClaim("oldEmailHash").asString();
        String userUuid = decodedJWT.getClaim("userUuid").asString();
        String subject = decodedJWT.getSubject();

        if (!"confirm".equals(subject) && !"cancel".equals(subject)) {

            throw new EmailChangeConfirmationTokenException("Неверный тип токена. Ожидается токен подтверждения");
        }

        ChangeEmailRequest changeRequest = changeEmailRequestRepository.findById(requestId)
                .orElseThrow(() -> new ChangeEmailRequestNotFoundException("Не могу найти запрос на изменение email с ID " + requestId));
        if (changeRequest.getCreatedAt().plus(3, ChronoUnit.DAYS).isBefore(Instant.now())) {

            throw new EmailChangeConfirmationLinkExpiredException("Срок действия ссылки истёк");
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
            status = Status.EMAIL_CHANGED;
            userCacheService.evictProfileCache(user.getUuidId());
        } else {
            changeRequest
                    .setSuccess(false)
                    .setCanceledFromOldMail(Instant.now());
            status = Status.EMAIL_CHANGE_CANCELED;
        }

        return new ServerResponse<Void>().setStatus(status);
    }

    @Override
    @Transactional
    public void completeEmailChangeAutomatically(ChangeEmailRequest request) {

        Instant created = request.getCreatedAt();
        Instant confirmed = request.getCodeConfirmed();

        boolean timeOut = created.plus(15, ChronoUnit.MINUTES).isBefore(Instant.now());
        boolean notConfirmed = confirmed == null || created.plusSeconds(600).isBefore(confirmed);

        ChangeEmailRequest managedRequest = changeEmailRequestRepository.findById(request.getId()).orElseThrow();

        // если запрос не подтверждён, то просто завершаю процесс
        if (timeOut && notConfirmed && !request.isCompleted()) {

            managedRequest
                    .setCompleted(true)
                    .setSuccess(false);
        }
        // если запрос подтверждён, то обновляю Email пользователя и завершаю процесс
        else if (timeOut && !notConfirmed && !request.isCompleted()) {

            User user = userRepository.findByEmailHash(request.getOldEmailHash()).orElseThrow(
                    () -> new UserNotFoundException("Не могу найти пользователя с email " + request.getOldEmailHash())
            );
            user
                    .setEmailIv(request.getNewEmailIv())
                    .setEmailEncrypted(request.getNewEmailEncrypted())
                    .setEmailHash(request.getNewEmailHash());
            userCacheService.evictProfileCache(user.getUuidId());
            managedRequest
                    .setCompleted(true)
                    .setSuccess(true);
        }
    }

    @Override
    @Transactional
    public ServerResponse<Void> handleForceCompleteChangeEmail(User currentUser, HttpServletRequest httpRequest) {

        ChangeEmailRequest request = changeEmailRequestRepository.findFirstNotCompleteByUser(currentUser.getId())
                .orElseThrow(() -> new ChangeEmailRequestNotFoundException("Не могу найти запрос на изменение email"));
        request
                .setCompleted(true)
                .setSuccess(false);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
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
