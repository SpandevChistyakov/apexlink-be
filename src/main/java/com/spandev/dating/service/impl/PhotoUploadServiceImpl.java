package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.photo.*;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.exception.photo.PhotoNotFoundException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.KafkaMessage;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.PhotoUploadService;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.MapperUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoUploadServiceImpl implements PhotoUploadService {

    private static final int PRESIGNED_TTL_SECONDS = 900; // 15 минут

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private static final long MAX_FILE_SIZE_BYTES = 15 * 1024L * 1024L;

    private final UserRepository userRepository;

    private final UserPhotoRepository userPhotoRepository;

    private final S3StorageService s3StorageService;

    private final HmacUtil hmacUtil;

    private final UserCacheService userCacheService;

    private final MapperUtil mapperUtil;

    private final KafkaTemplate<String, String> kafkaStringTemplate;

    @Value("${app.user.max-photos}")
    private Integer userMaxPhotos;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Override
    @Transactional
    public ServerResponse<PresignedUploadResponse> createPresignedUpload(PresignedUploadRequest req, User currentUser) {

        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(UserNotFoundException::new);

        // 1. Валидация contentType и размера
        if (!ALLOWED_CONTENT_TYPES.contains(req.getFileType().toLowerCase())) {
            return new ServerResponse<PresignedUploadResponse>().setStatus(Status.INVALID_FILE_TYPE);
        }
        if (req.getFileSize() > MAX_FILE_SIZE_BYTES) {
            return new ServerResponse<PresignedUploadResponse>().setStatus(Status.FILE_SIZE_EXCEEDED);
        }

        // 2. Лимит
        long currentCount = userPhotoRepository.countByUserIdAndStatusNotIn(
                user.getId(),
                List.of(PhotoStatus.UPLOADING.getId(), PhotoStatus.FAILED.getId()));
        if (currentCount >= userMaxPhotos) {
            log.warn("Photo limit reached for user {}", user.getUuidId());
            return new ServerResponse<PresignedUploadResponse>().setStatus(Status.PHOTO_LIMIT_REACHED);
        }

        // 3. Генерируем идентификаторы
        String photoIdStr = UUID.randomUUID().toString();
        String rootDir = hmacUtil.sha256(String.valueOf(user.getUuidId()));
        String extension = extensionFromContentType(req.getFileType());
        String s3KeyFolder = rootDir + "/" + photoIdStr;
        String originObject = s3KeyFolder + "/origin." + extension;

        // 4. Создаём запись в БД
        boolean isFirst = userPhotoRepository.findFirstByUser(user).isEmpty();
        UserPhoto photo = new UserPhoto()
                .setUser(user)
                .setDir(photoIdStr)
                .setS3Key(s3KeyFolder)
                .setExtension(extension)
                .setPhotoHash(null)
                .setUploadedAt(Instant.now())
                .setIsAvatar(isFirst)
                .setDescription(sanitize(req.getDescription()))
                .setStatus(PhotoStatus.UPLOADING)
                .setFinalStatus(FinalModerationStatus.PENDING)
                .setVerified(false)
                .setForVerification(false);

        photo = userPhotoRepository.save(photo);

        // 5. Генерируем presigned PUT
        String uploadUrl = s3StorageService.generatePresignedPutUrl(
                userPhotosBucket, originObject, PRESIGNED_TTL_SECONDS, req.getFileType());

        log.info("Created presigned upload photoId={} s3Key={}", photo.getId(), s3KeyFolder);

        PresignedUploadResponse payload = new PresignedUploadResponse()
                .setPhotoId(photo.getId())
                .setUploadUrl(uploadUrl)
                .setS3Key(s3KeyFolder);

        return new ServerResponse<PresignedUploadResponse>().setPayload(payload).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public ServerResponse<Void> confirmUpload(ConfirmUploadRequest req, User currentUser) {

        UserPhoto photo = userPhotoRepository.findByUserAndId(currentUser, req.getPhotoId())
                .orElseThrow(PhotoNotFoundException::new);

        // идемпотентность
        if (photo.getStatus() == PhotoStatus.UPLOADED
                || photo.getStatus() == PhotoStatus.PROCESSING
                || photo.getStatus() == PhotoStatus.PROCESSED) {
            log.info("confirmUpload idempotent for photoId={} status={}", photo.getId(), photo.getStatus());
            return new ServerResponse<Void>().setStatus(Status.SUCCESS);
        }
        if (photo.getStatus() != PhotoStatus.UPLOADING) {
            return new ServerResponse<Void>().setStatus(Status.BAD_REQUEST);
        }

        // Проверяем, что объект реально лежит в S3
        String originObject = photo.getS3Key() + "/origin." + photo.getExtension();
        if (!s3StorageService.objectExists(userPhotosBucket, originObject)) {
            log.warn("Object not found in S3: {}", originObject);
            photo.setStatus(PhotoStatus.FAILED);
            userPhotoRepository.save(photo);
            return new ServerResponse<Void>().setStatus(Status.FILE_PROCESSING_ERROR);
        }

        photo.setStatus(PhotoStatus.UPLOADED);
        photo.setUploadedAt(Instant.now());
        userPhotoRepository.save(photo);

        // Если это первое фото пользователя — делаем его аватаром
        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(UserNotFoundException::new);

        if (DEFAULT_AVATAR.equals(user.getAvatar())) {
            user.setAvatar(photo.getDir());
            user.setProfileVersion(user.getProfileVersion() + 1);
            user.setPhotoAccessVersion(user.getPhotoAccessVersion() + 1);
            userRepository.save(user);
            log.info("Первое фото photoId={} назначено аватаром для user={}", photo.getId(), user.getUuidId());
        }

        // Публикуем событие в Kafka
        PhotoUploadedEventDto event = new PhotoUploadedEventDto()
                .setPhotoId(photo.getId())
                .setUserId(photo.getUser().getId())
                .setUserUuid(photo.getUser().getUuidId().toString())
                .setS3Key(photo.getS3Key())
                .setExtension(photo.getExtension());

        if (req.getFaceBox() != null) {
            event.setFaceBox(req.getFaceBox());
        }

        KafkaMessage kafkaMessage = new KafkaMessage()
                .setEvent(PHOTO_UPLOADED_EVENT)
                .setMessage(mapperUtil.objToJsonString(event));

        kafkaStringTemplate.send(PHOTO_EVENTS_TOPIC, String.valueOf(photo.getId()), mapperUtil.objToJsonString(kafkaMessage));

        String cacheKey = USER_PHOTO_URL_KEY + user.getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        userCacheService.evictProfileCache(user.getUuidId());
        userCacheService.evictThumbnailUrlCache(user.getUuidId());

        log.info("Confirmed upload photoId={}, published event {}", photo.getId(), PHOTO_UPLOADED_EVENT);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    private String sanitize(String s) {

        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private String extensionFromContentType(String contentType) {

        return switch (contentType.toLowerCase()) {
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            default -> "jpg"; // jpeg, jpg
        };
    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<PhotoStatusResponse> getPhotoStatus(Long photoId, User currentUser) {

        UserPhoto photo = userPhotoRepository.findByUserAndId(currentUser, photoId)
                .orElseThrow(PhotoNotFoundException::new);

        PhotoStatusResponse payload = new PhotoStatusResponse()
                .setPhotoId(photo.getId())
                .setStatus(photo.getStatus() != null ? photo.getStatus().name() : null);

        return new ServerResponse<PhotoStatusResponse>().setPayload(payload).setStatus(Status.SUCCESS);
    }
}