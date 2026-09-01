package com.spandev.dating.aspect;

import com.spandev.dating.entity.User;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.exception.security.IllegalAccessTypeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.nio.file.AccessDeniedException;

@Aspect
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorizationAspect {

    @Around("@annotation(com.spandev.dating.annotation.RequireSuperAdmin)")
    public Object checkSuperAdmin(ProceedingJoinPoint joinPoint) throws Throwable {

        User currentUser = extractUser(joinPoint);

        if (!currentUser.getAccessType().isSuperAdmin()) {
            log.warn("У пользователя {} нет AccessType SUPER_ADMIN. Текущий тип: {}",
                    currentUser.getUuidId(),
                    currentUser.getAccessType().name());
            throw new IllegalAccessTypeException("Только SUPER_ADMIN имеет доступ к этому ресурсу");
        }

        return joinPoint.proceed();
    }

    @Around("@annotation(com.spandev.dating.annotation.RequireModerator)")
    public Object checkModerator(ProceedingJoinPoint joinPoint) throws Throwable {

        User currentUser = extractUser(joinPoint);

        if (!currentUser.getAccessType().hasModeratorRights()) {
            log.warn("У пользователя {} нет AccessType MODERATOR. Текущий тип: {}",
                    currentUser.getUuidId(),
                    currentUser.getAccessType().name());
            throw new IllegalAccessTypeException("Только MODERATOR, ADMIN, SUPER_ADMIN имеют доступ к этому ресурсу");
        }

        return joinPoint.proceed();
    }

    @Around("@annotation(com.spandev.dating.annotation.RequireSupportStaff)")
    public Object checkSupportStaff(ProceedingJoinPoint joinPoint) throws Throwable {

        User currentUser = extractUser(joinPoint);

        if (!currentUser.getAccessType().hasSupportRights()) {
            log.warn("У пользователя {} нет AccessType SUPPORT. Текущий тип: {}",
                    currentUser.getUuidId(),
                    currentUser.getAccessType().name());
            throw new IllegalAccessTypeException("Только SUPPORT, ADMIN, SUPER_ADMIN имеют доступ к этому ресурсу");
        }

        return joinPoint.proceed();
    }

    @Around("@annotation(com.spandev.dating.annotation.RequireAppUser)")
    public Object checkAppUser(ProceedingJoinPoint joinPoint) throws Throwable {

        User currentUser = extractUser(joinPoint);
        checkAccessType(currentUser);

        return joinPoint.proceed();
    }

    @Around("@annotation(com.spandev.dating.annotation.RequireVerifiedAppUser)")
    public Object checkVerifiedAppUser(ProceedingJoinPoint joinPoint) throws Throwable {

        User currentUser = extractUser(joinPoint);
        checkAccessType(currentUser);

        if (!currentUser.getVerified()) {
            log.warn("Пользователь не верифицирован. UUID: {}", currentUser.getUuidId());
            throw new IllegalAccessTypeException("Только верифицированные пользователи имеют доступ к этому ресурсу");
        }

        return joinPoint.proceed();
    }

    @Around("@annotation(com.spandev.dating.annotation.RequireVerifiedActiveAppUser)")
    public Object checkVerifiedActiveAppUser(ProceedingJoinPoint joinPoint) throws Throwable {

        User currentUser = extractUser(joinPoint);
        checkAccessType(currentUser);

        if (!currentUser.getVerified() || currentUser.getDeletionReason() != null) {
            log.warn("Пользователь не верифицирован или заблокирован. UUID: {}", currentUser.getUuidId());
            throw new IllegalAccessTypeException("Только верифицированные незаблокированные пользователи имеют доступ к этому ресурсу");
        }

        return joinPoint.proceed();
    }

    @Around("@annotation(com.spandev.dating.annotation.RequireActiveVerifiedAppUser)")
    public Object checkActiveVerifiedAppUser(ProceedingJoinPoint joinPoint) throws Throwable {

        User currentUser = extractUser(joinPoint);
        checkAccessType(currentUser);

        if (!currentUser.getVerified() || currentUser.getDeletedAt() != null) {
            log.warn("Нет прав на совершение действия. UUID: {}", currentUser.getUuidId());
            throw new AccessDeniedException("Нет прав на совершение действия");
        }

        return joinPoint.proceed();
    }

    private void checkAccessType(User currentUser) {

        if (!AccessType.APP_USER.equals(currentUser.getAccessType())) {
            log.warn("У пользователя {} нет AccessType APP_USER. Текущий тип: {}",
                    currentUser.getUuidId(),
                    currentUser.getAccessType().name());
            throw new IllegalAccessTypeException("Только APP_USER имеют доступ к этому ресурсу");
        }
    }

    private User extractUser(ProceedingJoinPoint joinPoint) {

        log.debug("Выполняется проверка доступа к профилю пользователя");

        Object[] args = joinPoint.getArgs();

        User currentUser = null;
        for (Object arg : args) {
            if (arg instanceof User) {
                currentUser = (User) arg;
                break;
            }
        }

        if (currentUser == null) {
            log.error("CurrentUser не найден в аргументах метода");
            throw new IllegalAccessTypeException("Пользователь не аутентифицирован");
        }

        return currentUser;
    }
}