package com.spandev.dating.service.impl;

import com.spandev.dating.adminService.iface.PhotoDescriptionModerationService;
import com.spandev.dating.dto.PhotoDescriptionDto;
import com.spandev.dating.dto.ProcessPhotoDto;
import com.spandev.dating.dto.S3TransferDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionResult;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.events.*;
import com.spandev.dating.exception.common.ActionNotAllowedException;
import com.spandev.dating.exception.photo.PhotoNotFoundException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserPhotoService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import com.spandev.dating.validator.iface.UserDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserPhotoServiceImpl implements UserPhotoService {

    private final UserRepository userRepository;

    private final UserDataValidator userDataValidator;

    private final UserCacheService userCacheService;

    private final UserPhotoRepository userPhotoRepository;

    private final PersonalDataValidator validator;

    private final S3StorageService storageService;

    private final HmacUtil hmacUtil;

    private final ApplicationEventPublisher eventPublisher;

    private final PhotoDescriptionModerationService moderationService;

    @Value("${app.minio.user.photos.bucket}")
    private String photoBucket;

    @Override
    @Transactional
    public void setMainPhoto(UUID userUuid, User currentUser, Long photoId) {

        ProcessPhotoDto photoDto = userDataValidator.validateSetMainPhotoPermission(userUuid, currentUser, photoId);
        User user = userRepository.findByUuidId(userUuid)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userUuid));

        userCacheService.evictPreviewGalleryUrls(user);

        userPhotoRepository.clearAvatarForUser(user.getId());

        photoDto.getMain().setIsAvatar(false);
        photoDto.getCandidate().setIsAvatar(true);
        user.setAvatar(photoDto.getCandidate().getDir());

        userPhotoRepository.save(photoDto.getCandidate());
        userRepository.save(user);

        userCacheService.evictProfileCache(user.getUuidId());
        userCacheService.evictUserGalleryUrlsCache(user.getUuidId());
        userCacheService.evictThumbnailUrlCache(user.getUuidId());

        String cacheKey = USER_PHOTO_URL_KEY + user.getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        user.setPhotoAccessVersion(user.getPhotoAccessVersion() + 1);

        // если пользователь неверифицирован, то не надо его класть/обновлять в ES
        // неверифицированный не должен быть в результатах выдачи
        if (user.getVerified()) {

            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
        }

        log.info("Main photo set to {} for user {}", photoId, userUuid);
    }

    @Override
    @Transactional
    public void deletePhoto(UUID userUuid, User currentUser, Long photoId) {

        if (!userUuid.equals(currentUser.getUuidId())) {
            log.warn("Попытка удалить фото. Запрещено! Инициатор: {}. Photo ID: {}",
                    currentUser.getUuidId(), photoId);
            throw new ActionNotAllowedException("Попытка удалить фото. Запрещено!");
        }

        User user = userRepository.findByUuidId(userUuid)
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя: " + userUuid));

        UserPhoto photoToDelete = userPhotoRepository.findByUserAndId(user, photoId)
                .orElseThrow(() -> new PhotoNotFoundException("Не могу найти фото: " + photoId));

        boolean wasAvatar = photoToDelete.getDir().equals(user.getAvatar());
        if (wasAvatar) {
            changeMainPhoto(user, "delete");
        }

        userPhotoRepository.delete(photoToDelete);
        deletePhotoFromMinio(photoToDelete);

        userCacheService.evictProfileCache(user.getUuidId());

        String cacheKey = USER_PHOTO_URL_KEY + user.getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);

        user.setProfileVersion(user.getProfileVersion() + 1);
        user.setPhotoAccessVersion(user.getPhotoAccessVersion() + 1);

        if (user.getVerified()) {

            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
        }
        eventPublisher.publishEvent(new PendingDescriptionCountChangedEvent());
        eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());
        eventPublisher.publishEvent(new VerificationStatusDtoChangedEvent().setUserUuid(user.getUuidId()));

        log.info("Фото {} удалено пользователем {}", photoId, userUuid);
    }

    private void deletePhotoFromMinio(UserPhoto photo) {

        String path = photo.getS3Key();
        if (path == null || path.isBlank()) {
            UUID userUuid = photo.getUser().getUuidId();
            String rootDir = hmacUtil.sha256(String.valueOf(userUuid));
            path = rootDir + "/" + photo.getDir();
        }

        S3TransferDto dto = new S3TransferDto()
                .setBucket(photoBucket)
                .setPath(path);

        storageService.deletePhoto(dto);
    }

    @Override
    @Transactional
    public ServerResponse<PhotoDescriptionDto> updatePhotoDescription(User currentUser, PhotoDescriptionDto descriptionDto) {

        String rawDescription = descriptionDto.getDescription();
        String description = rawDescription == null || rawDescription.isBlank() ? null : rawDescription.trim();
        validator.validatePhotoDescription(description);

        UserPhoto photo = userPhotoRepository
                .findByUserAndId(currentUser, descriptionDto.getPhotoId())
                .orElseThrow(() -> new PhotoNotFoundException(
                        "Не могу найти фото: " + descriptionDto.getPhotoId()
                ));

        DescriptionResult moderationResult = moderationService.moderate(photo.getId(), description);
        photo.setDescription(description);
        upgradePhotoVersion(currentUser);

        String cacheKey = USER_PHOTO_URL_KEY + currentUser.getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        userCacheService.evictProfileCache(currentUser.getUuidId());

        log.info("Описание фото обновлено. Фото: {}, Пользователь: {}",
                descriptionDto.getPhotoId(), currentUser.getUuidId());

        PhotoDescriptionDto result = new PhotoDescriptionDto();
        if (moderationResult == null) {

            result
                    .setDescModerationStatus("1")
                    .setAppealAllowed("0");
        } else {

            String aiVerdict = moderationResult.aiVerdict();
            result = new PhotoDescriptionDto()
                    .setDescModerationStatus(convertModerationStatus(aiVerdict))
                    .setAppealAllowed(REJECTED.equals(aiVerdict) ? "1" : "0");
        }

        return new ServerResponse<PhotoDescriptionDto>().setPayload(result).setStatus(Status.SUCCESS);
    }

    private String convertModerationStatus(String aiVerdict) {

        return REJECTED.equals(aiVerdict) ? "3" : CLEAN.equals(aiVerdict) ? "1" : "2";
    }

    private void upgradePhotoVersion(User currentUser) {

        User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseThrow(UserNotFoundException::new);
        user.setPhotoAccessVersion(user.getPhotoAccessVersion() + 1);
    }

    @Override
    public void changeMainPhoto(User user, String operation) {

        Long id = user.getId();
        String ava = user.getAvatar();
        FinalModerationStatus status = FinalModerationStatus.APPROVED;
        Optional<UserPhoto> newMain = userPhotoRepository.findFirstByUserAndFinalStatusAndVerifiedNotMain(id, ava, status);
        UserPhoto actualMain = userPhotoRepository.findByUserAndDir(user, ava).orElseThrow();

        // Если нет подтверждённого фото, ищем первое неподтверждённое
        if (newMain.isEmpty()) {

            newMain = userPhotoRepository.findFirstByUserNotMain(id, ava);

            if (user.getVerified()) {

                eventPublisher.publishEvent(new UserEvents.UserDeletedEvent(user.getId()));
                eventPublisher.publishEvent(new VerifiedStatusChangedEvent().setUserUuid(user.getUuidId()));
                user.setVerified(false);
            }

            if (newMain.isEmpty()) {

                // если это удаление последнего фото
                if ("delete".equals(operation)) {

                    user.setAvatar(DEFAULT_AVATAR);
                }
                evictUserPhotoCache(user);
                return;
            }
        }

        UserPhoto newMainPhoto = newMain.get();
        userPhotoRepository.clearAvatarForUser(user.getId());

        evictUserPhotoCache(user);

        actualMain.setIsAvatar(false);
        newMainPhoto.setIsAvatar(true);
        user.setAvatar(newMainPhoto.getDir());

        userPhotoRepository.save(newMainPhoto);
        userRepository.save(user);

        log.debug("Main photo changed for user {}", user.getId());
    }

    private void evictUserPhotoCache(User user) {

        userCacheService.evictPreviewGalleryUrls(user);
        userCacheService.evictUserGalleryUrlsCache(user.getUuidId());
        userCacheService.evictThumbnailUrlCache(user.getUuidId());
    }
}