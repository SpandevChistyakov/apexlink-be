package com.spandev.dating.service.impl;

import com.spandev.dating.dto.FileUploadRequest;
import com.spandev.dating.dto.MinioTransferDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.common.GetBytesException;
import com.spandev.dating.exception.photo.NotCorrectImageException;
import com.spandev.dating.exception.photo.PhotoDescriptionEmptyException;
import com.spandev.dating.exception.photo.PhotoDescriptionLengthException;
import com.spandev.dating.exception.photo.PhotoDescriptionSymbolsException;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.FileService;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.spi.IIORegistry;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.*;

import static com.spandev.dating.constant.RedisKey.USER_FULL_PHOTO_URL_KEY;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final UserRepository userRepository;

    private final MinioService minioService;

    private final UserPhotoRepository userPhotoRepository;

    private final PersonalDataValidator validator;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final UserCacheService userCacheService;

    private final RedisTemplate<String, UserPhotoUrl> userPhotoUrlRedisTemplate;

    @Value("${app.minio.user.photos.bucket}")
    private String minioProfileBucket;

    @Value("${app.user.max-photos}")
    private Integer userMaxPhotos;

    private static volatile boolean webPInitialized = false;

    private static synchronized void initWebPSupport() {

        if (!webPInitialized) {
            try {
                log.info("Initializing WebP image support...");

                // Сканирую все доступные плагины
                ImageIO.scanForPlugins();

                // Пытаюсь зарегистрировать WebP провайдер
                try {
                    Class<?> webpClass = Class.forName("com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi");
                    javax.imageio.spi.ImageReaderSpi provider =
                            (javax.imageio.spi.ImageReaderSpi) webpClass.getDeclaredConstructor().newInstance();
                    IIORegistry.getDefaultInstance().registerServiceProvider(provider);
                    log.info("Успешно зарегистрировал WebPImageReaderSpi");
                } catch (ClassNotFoundException e) {
                    log.warn("Не могу найти класс WebPImageReaderSpi, {}", e.getMessage());
                } catch (Exception e) {
                    log.warn("Ошибка при регистрации WebPImageReaderSpi: {}", e.getMessage());
                }

                webPInitialized = true;
                log.info("ImageIO readers available: {}",
                        String.join(", ", ImageIO.getReaderFormatNames()));

            } catch (Exception e) {
                log.error("Error initializing WebP support: {}", e.getMessage(), e);
            }
        }
    }

    @Override
    @Transactional
    public ServerResponse<Void> uploadFile(FileUploadRequest request, User currentUser) {

        User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseGet(() -> null);

        if (user == null) {

            log.warn("Не могу найти пользователя с UUID: {}", currentUser.getUuidId());
            return new ServerResponse<Void>().setStatus(Status.NOT_FOUND);
        }

        if (user.getUserPhotos().size() >= userMaxPhotos && uploadNotStarted(user, request)) {

            log.warn("Загрузка запрещена! У пользователя уже {} фото", currentUser.getUserPhotos().size());
            return new ServerResponse<Void>().setStatus(Status.SUCCESS);
        }

        MultipartFile multipartFile = request.getUserPic();
        String rawDescription = request.getDescription();
        String description = rawDescription == null || rawDescription.isBlank() ? null : rawDescription.trim();

        try {
            validator.validatePhotoDescription(description);

            validateImage(multipartFile);
        } catch (PhotoDescriptionEmptyException | PhotoDescriptionLengthException |
                 PhotoDescriptionSymbolsException e) {

            description = null;
        } catch (IOException e) {
            log.warn("Ошибка при валидации файла: {}", e.getMessage());
            return new ServerResponse<Void>().setStatus(Status.DATA_VALIDATION_ERROR);
        }

        String originalFilename = multipartFile.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains("__")) {

            return new ServerResponse<Void>().setStatus(Status.DATA_VALIDATION_ERROR);
        }

        Map<String, String> fileMeta = getFileMeta(multipartFile, description);

        saveUserPhoto(user, fileMeta);
        updateUserVersionFields(user);

        MinioTransferDto dto = buildDto(multipartFile, user.getUuidId());
        minioService.uploadFile(dto);
        clearPhotoUrlCache(user.getUuidId());
        userCacheService.evictProfileCache(user.getUuidId());
        applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    /**
     * Одна фотография грузится для разных контекстов - миниатюра, профиль и т.д.
     * И это разные запросы от клиента
     * В запросе содержится каталог, куда загружается фото - часть имени файла до "__"
     * Если у пользователя уже есть максимально допустимое количество фотографий,
     * то смотрим, есть ли указанный в запросе каталог, т.е. нужно завершить загрузку фото
     * для разных контекстов (они все хранятся в этом каталоге) или это новый файл и в этом
     * случае, если достигнуто максимальное количество фото, запрещаем загрузку
     */
    private boolean uploadNotStarted(User user, FileUploadRequest request) {

        String dir = extractDirFromFilename(request.getUserPic().getOriginalFilename());
        List<String> existingDirs = user.getUserPhotos().stream().map(UserPhoto::getDir).toList();

        return !existingDirs.contains(dir);
    }

    private String extractDirFromFilename(String filename) {

        return Objects.requireNonNull(filename).split("__")[0];
    }

    private void clearPhotoUrlCache(UUID userUuid) {

        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        String viewPhotosKey = USER_FULL_PHOTO_URL_KEY + userUuid;
        try {
            Boolean deleted1 = userPhotoUrlRedisTemplate.delete(cacheKey);
            Boolean deleted2 = userPhotoUrlRedisTemplate.delete(viewPhotosKey);
            if (deleted1 && deleted2) {
                log.debug("Кэш фото пользователя {} очищен", userUuid);
            }
        } catch (Exception e) {
            log.error("Ошибка при очистке кэша пользователя {}: {}",
                    userUuid, e.getMessage());
        }
    }

    private void updateUserVersionFields(User currentUser) {

        int profileVersion = currentUser.getProfileVersion();
        int photoAccessVersion = currentUser.getPhotoAccessVersion();

        currentUser.setProfileVersion(++profileVersion);
        currentUser.setPhotoAccessVersion(++photoAccessVersion);
    }

    private Map<String, String> getFileMeta(MultipartFile multipartFile, String description) {

        Map<String, String> meta = new HashMap<>();

        String originalFilename = multipartFile.getOriginalFilename();
        if (originalFilename == null) {
            throw new NotCorrectImageException("Имя файла не может быть null");
        }

        String[] parts = originalFilename.split("__");
        if (parts.length != 2) {
            throw new NotCorrectImageException("Некорректный формат имени файла");
        }

        String dir = parts[0];
        String filePart = parts[1];
        int dotIndex = filePart.lastIndexOf('.');
        String fileName;
        String ext;

        if (dotIndex > 0 && dotIndex < filePart.length() - 1) {
            fileName = filePart.substring(0, dotIndex);
            ext = filePart.substring(dotIndex + 1).toLowerCase();
        } else {
            fileName = filePart;
            ext = "webp"; // fallback
        }

        meta.put("dir", dir);
        meta.put("name", fileName);
        meta.put("ext", ext);
        meta.put("description", description);

        return meta;
    }

    private String getExtension(MultipartFile multipartFile) {

        String originalFilename = multipartFile.getOriginalFilename();
        if (originalFilename == null) {
            return ".webp"; // fallback webp
        }

        int lastDotIndex = originalFilename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == originalFilename.length() - 1) {
            return ".webp"; // fallback webp
        }

        String extension = originalFilename.substring(lastDotIndex + 1).toLowerCase();

        if (extension.equals("webp") || extension.equals("jpg") || extension.equals("jpeg") || extension.equals("png")) {
            return "." + extension;
        }

        return ".webp"; // fallback webp
    }

    private void saveUserPhoto(User currentUser, Map<String, String> fileMeta) {

        savePhoto(currentUser, fileMeta);
        if (currentUser.getAvatar().equals("default")) {
            currentUser.setAvatar(fileMeta.get("dir"));
        }
    }

    private void savePhoto(User currentUser, Map<String, String> fileMeta) {

        Optional<UserPhoto> mbUserPhoto = userPhotoRepository.findByUserAndDir(currentUser, fileMeta.get("dir"));
        Optional<UserPhoto> userPhotoList = userPhotoRepository.findFirstByUser(currentUser);

        if (mbUserPhoto.isEmpty()) {
            UserPhoto userPhoto = new UserPhoto()
                    .setUser(currentUser)
                    .setDir(fileMeta.get("dir"))
                    .setExtension(fileMeta.get("ext"))
                    .setDescription(fileMeta.get("description"))
                    .setUploadedAt(Instant.now())
                    .setIsAvatar(userPhotoList.isEmpty());

            userPhotoRepository.save(userPhoto);
        }
    }

    private MinioTransferDto buildDto(MultipartFile multipartFile, UUID userUuid) {

        String extension = getExtension(multipartFile);

        String originalFilename = multipartFile.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains("__")) {
            throw new NotCorrectImageException("Некорректный формат имени файла");
        }

        String[] parts = originalFilename.split("__");
        if (parts.length != 2) {
            throw new NotCorrectImageException("Некорректный формат имени файла");
        }

        log.debug("Creating MinioTransferDto for file: {}", originalFilename);

        MinioTransferDto dto =
                new MinioTransferDto()
                        .setFileData(getBytes(multipartFile))
                        .setExtension(extension)
                        .setPath(userUuid + "/" + parts[0] + "/")
                        .setFileName(parts[1])
                        .setBucket(minioProfileBucket);

        log.debug("MinioTransferDto created. Ext: {}, path: {}, fileName: {}",
                dto.getExtension(), dto.getPath(), dto.getFileName());

        return dto;
    }

    private void validateImage(MultipartFile file) throws IOException {
        // Инициализируем поддержку WebP при первом вызове
        initWebPSupport();

        String filename = file.getOriginalFilename();
        String fileExtension = getFileExtension(filename);

        log.debug("Validating image: {} ({} bytes, extension: {})",
                filename, file.getSize(), fileExtension);

        try (InputStream is = file.getInputStream()) {
            BufferedImage image = ImageIO.read(is);

            if (image == null) {
                log.error("Failed to read image as BufferedImage: {} (extension: {})",
                        filename, fileExtension);
                throw new NotCorrectImageException("Файл не является корректным изображением или поврежден");
            }

            int width = image.getWidth();
            int height = image.getHeight();

            log.debug("Image read successfully: {}x{} pixels ({}), format: {}",
                    width, height, filename, fileExtension);

            if (width <= 0 || height <= 0) {
                throw new NotCorrectImageException("Некорректные размеры изображения");
            }

            // 1. Проверка МАКСИМАЛЬНОГО размера (по большей стороне ≤ 4000)
            int maxSide = Math.max(width, height);
            if (maxSide > 4000) {
                throw new NotCorrectImageException(
                        String.format("Размер изображения превышает допустимые значения. " +
                                "Текущий размер: %dx%d, максимальная сторона: 4000px", width, height)
                );
            }

            // 2. Проверка соотношения сторон (0.5-2.0)
            float ratio = (float) width / height;
            if (ratio < 0.5f || ratio > 2.0f) {
                throw new NotCorrectImageException(
                        String.format("Некорректное соотношение сторон: %.2f. " +
                                "Допустимо от 0.5 до 2.0", ratio)
                );
            }

            // 3. Проверка размера файла (10MB)
            long maxSizeBytes = 10 * 1024L * 1024L;
            if (file.getSize() > maxSizeBytes) {
                throw new NotCorrectImageException(
                        String.format("Размер файла превышает допустимый лимит. " +
                                        "Текущий: %.2fMB, максимум: 10MB",
                                file.getSize() / (1024.0 * 1024.0))
                );
            }

            log.debug("Image validation passed: {}", filename);

        } catch (IOException e) {
            log.error("IO error validating image {}: {}", filename, e.getMessage(), e);
            throw e;
        } catch (NotCorrectImageException e) {
            log.warn("Image validation failed for {}: {}", filename, e.getMessage());
            throw e;
        }
    }

    private String getFileExtension(String filename) {

        if (filename == null) {
            return "unknown";
        }
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex > 0 && dotIndex < filename.length() - 1)
                ? filename.substring(dotIndex + 1).toLowerCase()
                : "unknown";
    }

    private byte[] getBytes(MultipartFile multipartFile) {

        byte[] bytes;
        try {
            bytes = multipartFile.getBytes();
        } catch (IOException e) {
            throw new GetBytesException(e.getMessage());
        }
        return bytes;
    }
}