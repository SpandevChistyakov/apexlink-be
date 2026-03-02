package com.spandev.dating.service.impl;

import com.spandev.dating.dto.MinioTransferDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.VideoUploadRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.VideoAnswer;
import com.spandev.dating.enums.VideoAnswerType;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.common.GetBytesException;
import com.spandev.dating.exception.video.InvalidVideoException;
import com.spandev.dating.exception.video.VideoAlreadyExistsException;
import com.spandev.dating.exception.video.VideoDurationException;
import com.spandev.dating.exception.video.VideoNotFoundException;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.VideoAnswerRepository;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.VideoFileService;
import com.spandev.dating.service.iface.WatermarkService;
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
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoFileServiceImpl implements VideoFileService {

    // Константы валидации
    private static final long MAX_VIDEO_SIZE = 100 * 1024 * 1024; // 100 MB

    private static final int MAX_DURATION_SECONDS = 60; // 60 секунд

    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "video/mp4",
            "video/avi",
            "video/mpeg",
            "video/quicktime",
            "video/x-msvideo",
            "video/x-m4v",
            "video/x-matroska"
    );

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            ".mp4", ".avi", ".mpeg", ".mov", ".m4v", ".mkv"
    );

    @Value("${app.watermark.enabled:true}")
    private boolean watermarkEnabled;

    @Value("${app.watermark.position}")
    private String watermarkPosition;

    @Value("${app.watermark.opacity}")
    private float watermarkOpacity;

    @Value("${app.minio.user.videos.bucket}")
    private String videoBucket;

    private final WatermarkService watermarkService;

    private final MinioService minioService;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final VideoAnswerRepository videoAnswerRepository;

    private final UserRepository userRepository;

    private final HmacUtil hmacUtil;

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
        if (videoFile == null || videoFile.isEmpty()) {
            throw new InvalidVideoException("Видео файл отсутствует");
        }

        File tempFile = null;
        try {
            // 2. Базовая валидация
            validateVideoFile(videoFile);

            // 3. Читаем файл в память один раз
            byte[] originalData = readFileToBytes(videoFile);
            log.debug("Файл прочитан в память: {} байт", originalData.length);

            // 4. Создаем временный файл для анализа
            tempFile = createTempFile(originalData, videoFile.getOriginalFilename());

            // 5. Вычисляем хэш файла
            String fileHash = hmacUtil.hmacForVideoHash(videoFile);
            log.debug("Хэш файла: {}", fileHash);

            // 6. Проверяем на дубликат
            checkForDuplicate(fileHash);

            // 7. Получаем длительность видео
            long duration = getVideoDuration(tempFile);
            log.debug("Длительность видео: {} секунд", duration);

            // 8. Определяем расширение и имя файла
            String extension = getFileExtension(videoFile.getOriginalFilename());
            String fileName = UUID.randomUUID() + extension;

            // 9. Накладываем водяной знак если нужно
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
                        watermarkApplied = false;
                    }

                } catch (Exception e) {
                    log.error("Ошибка при наложении водяного знака: {}. Используем оригинал.", e.getMessage());
                    finalData = originalData;
                    finalSize = videoFile.getSize();
                    watermarkApplied = false;
                }
            } else {
                log.info("Водяной знак отключен или недоступен. Используем оригинал.");
                finalData = originalData;
                finalSize = videoFile.getSize();
                watermarkApplied = false;
            }

            // 10. Сохраняем информацию о видео в базу
            saveVideoInfo(user, fileName, fileHash, videoFile, duration, finalSize, watermarkApplied);

            // 11. Обновляем версию профиля пользователя
            updateUserProfileVersion(user);

            // 12. Загружаем файл в MinIO
            MinioTransferDto transferDto = new MinioTransferDto()
                    .setFileData(finalData)
                    .setPath(user.getUuidId() + "/")
                    .setFileName(fileName)
                    .setBucket(videoBucket);

            minioService.uploadFile(transferDto);

            // 13. Публикуем событие об обновлении пользователя
            applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));

            // 14. Очищаем кэш пользователя
            userCacheService.evictProfileCache(user.getUuidId());
            userCacheService.evictVideoCache(user.getUuidId());

            log.info("Видео успешно загружено для пользователя {}: {} (водяной знак: {})",
                    user.getUuidId(), fileName, watermarkApplied);

            return new ServerResponse<Void>().setStatus(Status.SUCCESS);

        } catch (Exception e) {
            log.error("Ошибка при загрузке видео: {}", e.getMessage(), e);
            throw new GetBytesException("Ошибка при загрузке видео: " + e.getMessage());
        } finally {
            // 15. Удаляем временный файл
            deleteTempFile(tempFile);
        }
    }

    private void validateVideoFile(MultipartFile file) throws InvalidVideoException {
        // Проверка размера
        if (file.getSize() > MAX_VIDEO_SIZE) {
            throw new InvalidVideoException(
                    String.format("Размер видео превышает %d MB", MAX_VIDEO_SIZE / (1024 * 1024))
            );
        }

        // Проверка MIME типа
        String mimeType = file.getContentType();
        if (mimeType == null || !mimeType.startsWith("video/")) {
            throw new InvalidVideoException("Файл не является видео");
        }

        boolean validMimeType = ALLOWED_MIME_TYPES.stream()
                .anyMatch(allowed -> allowed.equalsIgnoreCase(mimeType));

        if (!validMimeType) {
            throw new InvalidVideoException(
                    String.format("Неподдерживаемый формат видео. Допустимые: %s",
                            String.join(", ", ALLOWED_MIME_TYPES))
            );
        }

        // Проверка расширения
        String originalName = file.getOriginalFilename();
        if (originalName != null) {
            String extension = getFileExtension(originalName).toLowerCase();
            boolean validExtension = ALLOWED_EXTENSIONS.stream()
                    .anyMatch(allowed -> allowed.equalsIgnoreCase(extension));

            if (!validExtension) {
                throw new InvalidVideoException(
                        String.format("Неподдерживаемое расширение файла. Допустимые: %s",
                                String.join(", ", ALLOWED_EXTENSIONS))
                );
            }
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
            public byte[] getBytes() throws IOException {

                return data;
            }

            @Override
            public InputStream getInputStream() throws IOException {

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
                .setCreatedAt(Instant.now());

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