package com.spandev.dating.service.impl;

import com.spandev.dating.dto.MinioTransferDto;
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
import com.spandev.dating.service.iface.MinioService;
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

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoFileServiceImpl implements VideoFileService {

    private final WatermarkService watermarkService;

    private final MinioService minioService;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final VideoAnswerRepository videoAnswerRepository;

    private final UserRepository userRepository;

    private final HmacUtil hmacUtil;

    private static final int MAX_DURATION_SECONDS = 60; // 60 секунд

    @Value("${app.watermark.enabled:true}")
    private boolean watermarkEnabled;

    @Value("${app.watermark.position}")
    private String watermarkPosition;

    @Value("${app.watermark.opacity}")
    private float watermarkOpacity;

    @Value("${app.minio.user.videos.bucket}")
    private String videoBucket;

    @Override
    @Transactional
    public ServerResponse<Void> uploadVideo(VideoUploadRequest request, User currentUser)
            throws InvalidVideoException, VideoAlreadyExistsException,
            VideoDurationException, GetBytesException {

        log.info("Начало загрузки видео для пользователя: {}", currentUser.getUuidId());

        // 1. Получаем актуального пользователя из базы
        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new InvalidVideoException("Пользователь не найден"));

        MultipartFile videoFile = request.getUserVideo();

        File tempFile = null;
        try {

            // 2. Читаем файл в память один раз
            byte[] originalData = readFileToBytes(videoFile);
            log.debug("Файл прочитан в память: {} байт", originalData.length);

            // 3. Создаем временный файл для анализа
            tempFile = createTempFile(originalData, videoFile.getOriginalFilename());

            // 4. Вычисляем хэш файла
            String fileHash = hmacUtil.hmacForVideoHash(videoFile);
            log.debug("Хэш файла: {}", fileHash);

            // 5. Проверяем на дубликат
            checkForDuplicate(fileHash);

            // 6. Получаем длительность видео
            long duration = getVideoDuration(tempFile);
            log.debug("Длительность видео: {} секунд", duration);

            // 7. Определяем расширение и имя файла
            String extension = getFileExtension(videoFile.getOriginalFilename());
            String fileName = UUID.randomUUID() + extension;

            // 8. Накладываем водяной знак если нужно
            byte[] finalData;
            long finalSize;
            boolean watermarkApplied = false;

            if (watermarkEnabled && watermarkService.isWatermarkAvailable()) {
                log.info("Попытка наложения водяного знака. Позиция: {}, прозрачность: {}",
                        watermarkPosition, watermarkOpacity);

                try {
                    // Создаем MultipartFile из оригинальных данных
                    MultipartFile videoForWatermark = createMultipartFileFromBytes(
                            originalData,
                            videoFile.getOriginalFilename(),
                            videoFile.getContentType()
                    );

                    // Накладываем водяной знак
                    MultipartFile watermarkedVideo = watermarkService.addWatermark(
                            videoForWatermark, watermarkPosition, watermarkOpacity
                    );

                    if (watermarkedVideo != null && watermarkedVideo.getSize() > 0) {
                        finalData = readFileToBytes(watermarkedVideo);
                        finalSize = watermarkedVideo.getSize();
                        watermarkApplied = true;

                        log.info("Водяной знак успешно наложен. Размер изменился с {} на {} байт",
                                videoFile.getSize(), finalSize);
                    } else {
                        log.warn("Сервис водяных знаков вернул пустой файл. Используем оригинал.");
                        finalData = originalData;
                        finalSize = videoFile.getSize();
                    }

                } catch (Exception e) {
                    log.error("Ошибка при наложении водяного знака: {}. Используем оригинал.", e.getMessage());
                    finalData = originalData;
                    finalSize = videoFile.getSize();
                }
            } else {
                log.info("Водяной знак отключен или недоступен. Используем оригинал.");
                finalData = originalData;
                finalSize = videoFile.getSize();
            }

            // 9. Сохраняем информацию о видео в базу
            saveVideoInfo(user, fileName, fileHash, videoFile, duration, finalSize, watermarkApplied);

            // 10. Обновляем версию профиля пользователя
            updateUserProfileVersion(user);

            // 11. Загружаем файл в MinIO
            String rootDir = hmacUtil.sha256(String.valueOf(user.getUuidId()));
            MinioTransferDto transferDto = new MinioTransferDto()
                    .setFileData(finalData)
                    .setPath(rootDir + "/")
                    .setFileName(fileName)
                    .setBucket(videoBucket);

            minioService.uploadFile(transferDto);

            // 12. Публикуем события об обновлении пользователя и появлении нового видео
            applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
            applicationEventPublisher.publishEvent(new PendingVideosCountChangedEvent());

            // 13. Очищаем кэш пользователя
            userCacheService.evictProfileCache(user.getUuidId());
            userCacheService.evictVideoCache(user.getUuidId());

            log.info("Видео успешно загружено для пользователя {}: {} (водяной знак: {})",
                    user.getUuidId(), fileName, watermarkApplied);

            return new ServerResponse<Void>().setStatus(Status.SUCCESS);

        } catch (VideoAlreadyExistsException e) {

            log.error("Ошибка при загрузке видео: {}", e.getMessage(), e);
            throw new VideoAlreadyExistsException("Ошибка при загрузке видео: " + e.getMessage());
        } catch (Exception e) {

            log.error("Ошибка при загрузке видео: {}", e.getMessage(), e);
            throw new GetBytesException("Ошибка при загрузке видео: " + e.getMessage());
        } finally {
            // 14. Удаляем временный файл
            deleteTempFile(tempFile);
        }
    }

    private byte[] readFileToBytes(MultipartFile file) throws GetBytesException {

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             InputStream inputStream = file.getInputStream()) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new GetBytesException("Ошибка при чтении файла: " + e.getMessage());
        }
    }

    private File createTempFile(byte[] data, String originalName) throws GetBytesException {

        File tempFile = null;
        try {
            String extension = getFileExtension(originalName);
            tempFile = File.createTempFile("video_", extension);

            Files.write(tempFile.toPath(), data);
            return tempFile;

        } catch (IOException e) {
            deleteTempFile(tempFile);
            throw new GetBytesException("Ошибка при создании временного файла: " + e.getMessage());
        }
    }

    private String getFileExtension(String filename) {

        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf('.'));
        }
        return ".mp4";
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

    private MultipartFile createMultipartFileFromBytes(byte[] data, String filename, String contentType) {

        return new MultipartFile() {
            @Override
            public String getName() {

                return "video";
            }

            @Override
            public String getOriginalFilename() {

                return filename;
            }

            @Override
            public String getContentType() {

                return contentType;
            }

            @Override
            public boolean isEmpty() {

                return data == null || data.length == 0;
            }

            @Override
            public long getSize() {

                return data.length;
            }

            @Override
            public byte[] getBytes() {

                return data;
            }

            @Override
            public InputStream getInputStream() {

                return new java.io.ByteArrayInputStream(data);
            }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {

                Files.write(dest.toPath(), data);
            }
        };
    }

    private void saveVideoInfo(User user, String fileName, String fileHash,
                               MultipartFile videoFile, long duration, long fileSize, boolean hasWatermark) {

        VideoAnswer videoAnswer = new VideoAnswer()
                .setUser(user)
                .setFileName(fileName)
                .setAnswerType(VideoAnswerType.GREETING)
                .setVideoHash(fileHash)
                .setFileSize(fileSize)
                .setDuration(duration)
                .setMimeType(videoFile.getContentType())
                .setHasWatermark(hasWatermark)
                .setFinalStatus(FinalModerationStatus.PENDING);

        videoAnswerRepository.save(videoAnswer);

        log.info("Информация о видео сохранена. Пользователь: {}, файл: {}, длительность: {}с, размер: {}б, водяной знак: {}",
                user.getUuidId(), fileName, duration, fileSize, hasWatermark);
    }

    private void updateUserProfileVersion(User user) {

        int newVersion = user.getProfileVersion() + 1;
        user.setProfileVersion(newVersion);
        userRepository.save(user);

        log.debug("Версия профиля пользователя обновлена до: {}", newVersion);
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

            String videoPath = currentUser.getUuidId() + "/" + fileName;
            videoAnswerRepository.delete(answer.get());
            minioService.deleteObject(videoBucket, videoPath);
            userCacheService.evictVideoCache(currentUser.getUuidId());
            log.info("Видео удалил. Кэш почистил. Я молодец");
        } else {

            log.error("Не могу найти видео пользователя {} с fileName {}", currentUser.getUuidId(), fileName);
            throw new VideoNotFoundException(String.format("Не могу найти видео с fileName: %s", fileName));
        }
    }
}