package com.spandev.dating.service.impl;

import com.spandev.dating.dto.S3TransferDto;
import com.spandev.dating.dto.photo.FaceBox;
import com.spandev.dating.dto.photo.FaceBoxDto;
import com.spandev.dating.dto.photo.PhotoProcessedEventDto;
import com.spandev.dating.dto.photo.PhotoUploadedEventDto;
import com.spandev.dating.entity.PhotoDuplicate;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoCropVariant;
import com.spandev.dating.enums.PhotoStatus;
import com.spandev.dating.events.PendingPhotosCountChangedEvent;
import com.spandev.dating.events.VerificationStatusDtoChangedEvent;
import com.spandev.dating.exception.photo.PhotoNotFoundException;
import com.spandev.dating.model.KafkaMessage;
import com.spandev.dating.repository.PhotoDuplicateRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.ImageProcessingService;
import com.spandev.dating.service.iface.PhotoProcessingService;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.spandev.dating.constant.Constants.PHOTO_EVENTS_TOPIC;
import static com.spandev.dating.constant.Constants.PHOTO_PROCESSED_EVENT;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoProcessingServiceImpl implements PhotoProcessingService {

    private static final int PARALLELISM = 4;

    private final UserPhotoRepository userPhotoRepository;

    private final PhotoDuplicateRepository photoDuplicateRepository;

    private final S3StorageService s3StorageService;

    private final ImageProcessingService imageProcessingService;

    private final HmacUtil hmacUtil;

    private final MapperUtil mapperUtil;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher eventPublisher;

    private final KafkaTemplate<String, String> kafkaStringTemplate;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    private final ExecutorService executor = Executors.newFixedThreadPool(PARALLELISM);

    @Override
    @Transactional
    public void processUploadedPhoto(PhotoUploadedEventDto event) {

        Long photoId = event.getPhotoId();
        log.info("[DEBUG] processUploadedPhoto STARTED photoId={}, s3Key={}", photoId, event.getS3Key());
        log.info("Начинаю обработку фото photoId={} s3Key={}", photoId, event.getS3Key());

        UserPhoto photo = userPhotoRepository.findByIdWithUser(photoId)
                .orElseThrow(PhotoNotFoundException::new);

        User user = photo.getUser();

        if (photo.getStatus() == PhotoStatus.PROCESSED) {
            log.info("Фото уже обработано, пропускаю photoId={}", photoId);
            return;
        }

        photo.setStatus(PhotoStatus.PROCESSING);
        userPhotoRepository.save(photo);

        try {
            // 1. Скачиваем оригинал
            String originObject = event.getS3Key() + "/origin." + event.getExtension();
            byte[] originBytes = s3StorageService.downloadAsBytes(userPhotosBucket, originObject);

            // 2. Хэш + проверка дубликата
            String photoHash = hmacUtil.hmacForPhotoHash(originBytes);
            Optional<UserPhoto> duplicate = userPhotoRepository.findByPhotoHash(photoHash);

            if (duplicate.isPresent()) {
                log.warn("Дубликат photoId={}. Оригинал: photoId={}, user={}",
                        photoId, duplicate.get().getId(), duplicate.get().getUser().getUuidId());

                saveDuplicateData(duplicate.get(), user);

                // Удаляем origin из S3 — он не нужен
                try {
                    s3StorageService.deleteObject(userPhotosBucket, originObject);
                } catch (Exception e) {
                    log.warn("Не удалось удалить origin дубликата из S3: {}", e.getMessage());
                }

                UUID userUuid = user.getUuidId();
                log.info("[DEBUG] Инвалидирую кэш для user={} (причина: duplicate)", userUuid);
                String cacheKey = USER_PHOTO_URL_KEY + userUuid;
                userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
                userCacheService.evictProfileCache(userUuid);
                userCacheService.evictThumbnailUrlCache(userUuid);
                log.info("[DEBUG] Кэш инвалидирован для user={} (duplicate)", userUuid);

                // Удаляем запись из БД — она не должна занимать слот
                userPhotoRepository.delete(photo);
                log.info("[DEBUG] Дубликат photoId={} удалён из БД", photoId);

                log.info("[DEBUG] processUploadedPhoto FINISHED photoId={}, result=DUPLICATE", photoId);
                publishProcessed(event, false, "PHOTO_ALREADY_EXISTS");
                return;
            }

            // 3. Читаем размеры исходника для нормализации faceBox
            BufferedImage sourceImg = ImageIO.read(new ByteArrayInputStream(originBytes));
            if (sourceImg == null) {
                throw new RuntimeException("Не удалось прочитать origin для photoId=" + photoId);
            }
            int srcW = sourceImg.getWidth();
            int srcH = sourceImg.getHeight();

            // 4. Нормализованный faceBox → пиксели исходника
            FaceBox faceBoxPx = toPixels(event.getFaceBox(), srcW, srcH);

            // 5. Параллельно генерим варианты
            PhotoCropVariant[] variants = PhotoCropVariant.defaultVariants();
            CompletableFuture<?>[] futures = new CompletableFuture[variants.length];

            for (int i = 0; i < variants.length; i++) {
                PhotoCropVariant variant = variants[i];
                futures[i] = CompletableFuture.runAsync(() -> {
                    try {
                        byte[] processed = imageProcessingService.process(originBytes, variant, faceBoxPx);

                        S3TransferDto dto = new S3TransferDto()
                                .setBucket(userPhotosBucket)
                                .setPath(event.getS3Key())
                                .setFileName(variant.getFileName() + ".webp")
                                .setFileData(processed)
                                .setExtension("webp");

                        s3StorageService.uploadFile(dto);
                        log.info("Variant {} uploaded for photoId={} ({} bytes)",
                                variant.getFileName(), photoId, processed.length);
                    } catch (Exception e) {
                        log.error("Variant {} failed for photoId={}: {}",
                                variant.getFileName(), photoId, e.getMessage(), e);
                        throw new RuntimeException(e);
                    }
                }, executor);
            }

            CompletableFuture.allOf(futures).get(60, TimeUnit.SECONDS);

            // 6. Обновляем запись (хэш уже посчитан выше)
            photo.setStatus(PhotoStatus.PROCESSED);
            photo.setExtension("webp");
            photo.setPhotoHash(photoHash);
            userPhotoRepository.save(photo);
            log.info("[DEBUG] photoId={} переведён в PROCESSED", photoId);

            UUID userUuid = user.getUuidId();
            log.info("[DEBUG] Инвалидирую кэш для user={} (причина: successfully-processed)", userUuid);
            String cacheKey = USER_PHOTO_URL_KEY + userUuid;
            userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
            userCacheService.evictProfileCache(userUuid);
            userCacheService.evictThumbnailUrlCache(userUuid);
            log.info("[DEBUG] Кэш инвалидирован для user={} (successfully-processed)", userUuid);

            // Публикуем события для модерации
            if (user.getPhotoVerificationStatus() != null && user.getPhotoVerificationStatus() == 1) {
                eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());
                eventPublisher.publishEvent(
                        new VerificationStatusDtoChangedEvent().setUserUuid(user.getUuidId())
                );
            }

            log.info("[DEBUG] processUploadedPhoto FINISHED photoId={}, result=PROCESSED", photoId);

            log.info("Фото успешно обработано photoId={}", photoId);
            publishProcessed(event, true, null);

        } catch (Exception e) {
            log.error("Ошибка обработки photoId={}: {}", photoId, e.getMessage(), e);

            // Убедимся, что photo ещё в БД (не удалено в ветке дубликата)
            userPhotoRepository.findById(photoId).ifPresent(p -> {
                p.setStatus(PhotoStatus.FAILED);
                userPhotoRepository.save(p);
            });

            log.info("[DEBUG] processUploadedPhoto FINISHED photoId={}, result=FAILED", photoId);
            publishProcessed(event, false, e.getMessage());
        }
    }

    /**
     * Преобразует нормализованный (0..1) faceBox в пиксели исходника.
     */
    private FaceBox toPixels(FaceBoxDto dto, int srcW, int srcH) {

        if (dto == null) return null;
        if (dto.getX() == null || dto.getY() == null
                || dto.getWidth() == null || dto.getHeight() == null) {
            return null;
        }
        return new FaceBox(
                (int) Math.round(dto.getX() * srcW),
                (int) Math.round(dto.getY() * srcH),
                (int) Math.round(dto.getWidth() * srcW),
                (int) Math.round(dto.getHeight() * srcH)
        );
    }

    private void saveDuplicateData(UserPhoto originalPhoto, com.spandev.dating.entity.User loaderUser) {

        PhotoDuplicate duplicate = new PhotoDuplicate()
                .setOwnerUser(originalPhoto.getUser())
                .setLoaderUser(loaderUser)
                .setUserPhoto(originalPhoto)
                .setPhotoHash(originalPhoto.getPhotoHash())
                .setUploadedAt(Instant.now());
        photoDuplicateRepository.save(duplicate);
    }

    private void publishProcessed(PhotoUploadedEventDto src, boolean success, String error) {

        PhotoProcessedEventDto payload = new PhotoProcessedEventDto()
                .setPhotoId(src.getPhotoId())
                .setUserId(src.getUserId())
                .setUserUuid(src.getUserUuid())
                .setS3Key(src.getS3Key())
                .setExtension("webp")
                .setSuccess(success)
                .setErrorMessage(error);

        KafkaMessage message = new KafkaMessage()
                .setEvent(PHOTO_PROCESSED_EVENT)
                .setMessage(mapperUtil.objToJsonString(payload));

        kafkaStringTemplate.send(
                PHOTO_EVENTS_TOPIC,
                String.valueOf(src.getPhotoId()),
                mapperUtil.objToJsonString(message));
    }
}