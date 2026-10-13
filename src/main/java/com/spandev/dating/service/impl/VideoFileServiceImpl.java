package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.VideoUploadRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.VideoAnswer;
import com.spandev.dating.enums.VideoAnswerType;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.events.PendingVideosCountChangedEvent;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.common.GetBytesException;
import com.spandev.dating.exception.video.InvalidVideoException;
import com.spandev.dating.exception.video.VideoAlreadyExistsException;
import com.spandev.dating.exception.video.VideoDurationException;
import com.spandev.dating.exception.video.VideoNotFoundException;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.VideoAnswerRepository;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.VideoFileService;
import com.spandev.dating.service.iface.WatermarkService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.info.MultimediaInfo;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoFileServiceImpl implements VideoFileService {

    private final WatermarkService watermarkService;

    private final S3StorageService storageService;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final VideoAnswerRepository videoAnswerRepository;

    private final UserRepository userRepository;

    private final HmacUtil hmacUtil;

    private static final int MAX_DURATION_SECONDS = 60;

    @Value("${app.watermark.enabled:true}")
    private boolean watermarkEnabled;

    @Value("${app.watermark.position}")
    private String watermarkPosition;

    @Value("${app.watermark.opacity}")
    private float watermarkOpacity;

    @Value("${app.minio.user.videos.bucket}")
    private String videoBucket;

    @Value("${app.video.temp.dir:/tmp/video_processing}")
    private String tempDir;

    @Override
    @Transactional
    public ServerResponse<Void> uploadVideo(VideoUploadRequest request, User currentUser)
            throws InvalidVideoException, VideoAlreadyExistsException,
            VideoDurationException, GetBytesException {

        log.info("Начало загрузки видео для пользователя: {}", currentUser.getUuidId());

        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new InvalidVideoException("Пользователь не найден"));

        MultipartFile videoFile = request.getUserVideo();

        // Сохраняем метаданные ДО transferTo — иначе MultipartFile "израсходован"
        String originalFilename = videoFile.getOriginalFilename();
        String contentType = videoFile.getContentType();
        String extension = getFileExtension(originalFilename);

        File tempFile = null;
        File watermarkedFile = null;

        try {
            // 1. Сохраняем оригинал на диск (без heap)
            File tempDirFile = new File(tempDir);
            if (!tempDirFile.exists()) {
                tempDirFile.mkdirs();
            }

            tempFile = File.createTempFile("video_", extension, tempDirFile);
            videoFile.transferTo(tempFile);
            log.debug("Файл сохранён на диск: {} ({} байт)",
                    tempFile.getAbsolutePath(), tempFile.length());

            // 2. Хэш — считаем из File, НЕ из MultipartFile (он уже "израсходован")
            String fileHash = hmacUtil.hmacForVideoHash(tempFile);
            log.debug("Хэш файла: {}", fileHash);

            // 3. Проверка на дубликат
            checkForDuplicate(fileHash);

            // 4. Длительность
            long duration = getVideoDuration(tempFile);
            log.debug("Длительность видео: {} секунд", duration);

            // 5. Имя файла
            String fileName = UUID.randomUUID() + extension;

            // 6. Watermark (работает с файлами, не с byte[])
            File finalFile;
            long finalSize;
            boolean watermarkApplied = false;

            if (watermarkEnabled && watermarkService.isWatermarkAvailable()) {
                log.info("Наложение водяного знака. Позиция: {}, прозрачность: {}",
                        watermarkPosition, watermarkOpacity);

                try {
                    watermarkedFile = watermarkService.addWatermark(
                            tempFile, watermarkPosition, watermarkOpacity
                    );

                    if (watermarkedFile != null && watermarkedFile.exists()
                            && watermarkedFile.length() > 0) {
                        finalFile = watermarkedFile;
                        finalSize = watermarkedFile.length();
                        watermarkApplied = true;
                        log.info("Водяной знак наложен. Размер: {} байт", finalSize);
                    } else {
                        log.warn("Сервис вернул пустой файл. Используем оригинал.");
                        finalFile = tempFile;
                        finalSize = tempFile.length();
                    }
                } catch (Exception e) {
                    log.error("Ошибка наложения водяного знака: {}. Используем оригинал.",
                            e.getMessage());
                    finalFile = tempFile;
                    finalSize = tempFile.length();
                }
            } else {
                log.info("Водяной знак отключён или недоступен. Используем оригинал.");
                finalFile = tempFile;
                finalSize = tempFile.length();
            }

            // 7. Сохраняем инфо в БД
            saveVideoInfo(user, fileName, fileHash, contentType, duration, finalSize, watermarkApplied);

            // 8. Обновляем версию профиля
            updateUserProfileVersion(user);

            // 9. Загружаем в MinIO стримом
            String rootDir = hmacUtil.sha256(String.valueOf(user.getUuidId()));
            try (InputStream is = new FileInputStream(finalFile)) {
                storageService.uploadFileStreamed(
                        videoBucket,
                        rootDir + "/",
                        fileName,
                        is,
                        finalFile.length()
                );
            }

            // 10. События + кэш
            applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
            applicationEventPublisher.publishEvent(new PendingVideosCountChangedEvent());
            userCacheService.evictProfileCache(user.getUuidId());
            userCacheService.evictVideoCache(user.getUuidId());

            log.info("Видео успешно загружено для {}: {} (водяной знак: {})",
                    user.getUuidId(), fileName, watermarkApplied);

            return new ServerResponse<Void>().setStatus(Status.SUCCESS);

        } catch (VideoAlreadyExistsException e) {
            log.error("Ошибка при загрузке видео: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при загрузке видео: {}", e.getMessage(), e);
            throw new GetBytesException("Ошибка при загрузке видео: " + e.getMessage());
        } finally {
            // Удаляем временные файлы
            deleteTempFile(tempFile);
            if (watermarkedFile != null && !watermarkedFile.equals(tempFile)) {
                deleteTempFile(watermarkedFile);
            }
        }
    }

    private void checkForDuplicate(String fileHash) throws VideoAlreadyExistsException {

        Optional<VideoAnswer> existingVideo = videoAnswerRepository.findByVideoHash(fileHash);
        if (existingVideo.isPresent()) {
            throw new VideoAlreadyExistsException("Такое видео уже было загружено");
        }
    }

    private long getVideoDuration(File videoFile) throws InvalidVideoException, VideoDurationException {

        try {
            MultimediaObject multimediaObject = new MultimediaObject(videoFile);
            MultimediaInfo info = multimediaObject.getInfo();

            if (info == null || info.getDuration() <= 0) {
                throw new InvalidVideoException("Не удалось определить длительность видео");
            }

            long durationSeconds = info.getDuration() / 1000;

            if (durationSeconds > MAX_DURATION_SECONDS) {
                throw new VideoDurationException(
                        String.format("Длительность видео %d секунд превышает максимальную %d секунд",
                                durationSeconds, MAX_DURATION_SECONDS)
                );
            }

            return durationSeconds;

        } catch (Exception e) {
            if (e instanceof VideoDurationException) {
                throw (VideoDurationException) e;
            }
            throw new InvalidVideoException("Ошибка при анализе видео: " + e.getMessage());
        }
    }

    private void saveVideoInfo(User user, String fileName, String fileHash, String contentType,
                               long duration, long fileSize, boolean hasWatermark) {

        VideoAnswer videoAnswer = new VideoAnswer()
                .setUser(user)
                .setFileName(fileName)
                .setAnswerType(VideoAnswerType.GREETING)
                .setVideoHash(fileHash)
                .setFileSize(fileSize)
                .setDuration(duration)
                .setMimeType(contentType)
                .setHasWatermark(hasWatermark)
                .setFinalStatus(FinalModerationStatus.PENDING);

        videoAnswerRepository.save(videoAnswer);

        log.info("Информация о видео сохранена. Пользователь: {}, файл: {}, размер: {}б",
                user.getUuidId(), fileName, fileSize);
    }

    private void updateUserProfileVersion(User user) {

        int newVersion = user.getProfileVersion() + 1;
        user.setProfileVersion(newVersion);
        userRepository.save(user);
        log.debug("Версия профиля обновлена до: {}", newVersion);
    }

    private String getFileExtension(String filename) {

        if (filename != null && filename.contains(".")) {
            String ext = filename.substring(filename.lastIndexOf('.'));
            if (ext.matches("^\\.[a-zA-Z0-9]{1,5}$")) {
                return ext.toLowerCase();
            }
        }
        return ".mp4";
    }

    private void deleteTempFile(File file) {

        if (file != null && file.exists()) {
            try {
                if (!file.delete()) {
                    log.warn("Не удалось удалить временный файл: {}", file.getAbsolutePath());
                    file.deleteOnExit();
                }
            } catch (Exception e) {
                log.warn("Ошибка при удалении временного файла: {}", e.getMessage());
            }
        }
    }

    @Override
    @Transactional
    public void deleteVideo(User currentUser, String fileName) {

        Optional<VideoAnswer> answer = videoAnswerRepository.findByUserAndFileName(currentUser, fileName);

        if (answer.isPresent()) {

            String rootDir = hmacUtil.sha256(String.valueOf(currentUser.getUuidId()));
            String videoPath = rootDir + "/" + fileName;

            videoAnswerRepository.delete(answer.get());
            storageService.deleteObject(videoBucket, videoPath);
            userCacheService.evictVideoCache(currentUser.getUuidId());

            log.info("Видео удалено: {}", fileName);
        } else {
            log.error("Не могу найти видео пользователя {} с fileName {}",
                    currentUser.getUuidId(), fileName);
            throw new VideoNotFoundException(String.format("Не могу найти видео с fileName: %s", fileName));
        }
    }
}