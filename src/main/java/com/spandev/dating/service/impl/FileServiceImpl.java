//package com.spandev.dating.service.impl;
//
//import com.spandev.dating.adminService.iface.PhotoDescriptionModerationService;
//import com.spandev.dating.dto.FileUploadRequest;
//import com.spandev.dating.dto.S3TransferDto;
//import com.spandev.dating.dto.ServerResponse;
//import com.spandev.dating.entity.PhotoDuplicate;
//import com.spandev.dating.entity.User;
//import com.spandev.dating.entity.UserPhoto;
//import com.spandev.dating.enums.PhotoStatus;
//import com.spandev.dating.enums.moderation.FinalModerationStatus;
//import com.spandev.dating.events.PendingPhotosCountChangedEvent;
//import com.spandev.dating.events.VerificationStatusDtoChangedEvent;
//import com.spandev.dating.exception.photo.*;
//import com.spandev.dating.exception.user.UserNotFoundException;
//import com.spandev.dating.repository.PhotoDuplicateRepository;
//import com.spandev.dating.repository.UserPhotoRepository;
//import com.spandev.dating.repository.UserRepository;
//import com.spandev.dating.service.iface.FileService;
//import com.spandev.dating.service.iface.S3StorageService;
//import com.spandev.dating.service.iface.UserCacheService;
//import com.spandev.dating.service.util.FileServiceUtil;
//import com.spandev.dating.service.util.HmacUtil;
//import com.spandev.dating.service.util.Status;
//import com.spandev.dating.service.util.UtilService;
//import com.spandev.dating.validator.iface.PersonalDataValidator;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.ApplicationEventPublisher;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.multipart.MultipartFile;
//
//import javax.imageio.ImageIO;
//import javax.imageio.ImageReader;
//import javax.imageio.stream.ImageInputStream;
//import java.awt.image.BufferedImage;
//import java.io.IOException;
//import java.io.InputStream;
//import java.time.Instant;
//import java.util.*;
//
//import static com.spandev.dating.constant.Constants.DEFAULT_AVATAR;
//import static com.spandev.dating.constant.Constants.WEBP;
//import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class FileServiceImpl implements FileService {
//
//    private final UserRepository userRepository;
//
//    private final S3StorageService storageService;
//
//    private final UserPhotoRepository userPhotoRepository;
//
//    private final PersonalDataValidator validator;
//
//    private final ApplicationEventPublisher eventPublisher;
//
//    private final UserCacheService userCacheService;
//
//    private final HmacUtil hmacUtil;
//
//    private final UtilService utilService;
//
//    private final PhotoDuplicateRepository photoDuplicateRepository;
//
//    private final PhotoDescriptionModerationService descriptionModerationService;
//
//    private final FileServiceUtil fileServiceUtil;
//
//    @Value("${app.minio.user.photos.bucket}")
//    private String minioProfileBucket;
//
//    @Value("${app.user.max-photos}")
//    private Integer userMaxPhotos;
//
//    private static final String ORIGIN = "origin";
//
//    // Константы для валидации изображений
//    private static final long MAX_FILE_SIZE_BYTES = 15 * 1024L * 1024L; // 15MB
//
//    private static final int MAX_IMAGE_DIMENSION = 5000;
//
//    private static final float MIN_ASPECT_RATIO = 0.5f;
//
//    private static final float MAX_ASPECT_RATIO = 2.0f;
//
//    private static final long PHOTO_STREAMING_THRESHOLD = 5 * 1024 * 1024; // 5MB
//
//    @Override
//    @Transactional
//    public ServerResponse<Void> uploadFile(FileUploadRequest request, User currentUser) {
//
//        User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseThrow(UserNotFoundException::new);
//
//        if (isPhotoLimitReached(user, request)) {
//
//            log.warn("Загрузка запрещена! У пользователя {} уже {} фото",
//                    user.getUuidId(), user.getUserPhotos().size());
//            return new ServerResponse<Void>().setStatus(Status.PHOTO_LIMIT_REACHED);
//        }
//
//        MultipartFile multipartFile = request.getUserPic();
//        String description = sanitizeDescription(request.getDescription());
//        String photoHash = null;
//
//        try {
//
//            Optional<UserPhoto> optUserPhoto = userPhotoRepository.findByUserAndDir(currentUser, request.getDir());
//
//            // Первым с фронта ожидается оригинал фото, далее нарезки для всех контекстов
//            if (ORIGIN.equals(request.getCropInfo()) && optUserPhoto.isEmpty()) {
//
//                photoHash = calculatePhotoHash(multipartFile);
//                validatePhotoUniqueness(photoHash, currentUser);
//            }
//            validator.validatePhotoDescription(description);
//            validateImage(multipartFile);
//        } catch (PhotoAlreadyExistsException e) {
//
//            return new ServerResponse<Void>().setStatus(Status.PHOTO_ALREADY_EXISTS);
//        } catch (PhotoDescriptionEmptyException | PhotoDescriptionLengthException |
//                 PhotoDescriptionSymbolsException e) {
//
//            request.setDescription(null);
//        } catch (IOException e) {
//
//            log.error("Ошибка при валидации файла: {}", e.getMessage(), e);
//            return new ServerResponse<Void>().setStatus(Status.DATA_VALIDATION_ERROR);
//        }
//
//        Map<String, String> fileMeta = extractFileMetadata(request, photoHash);
//        handlePhotoAndDescription(user, fileMeta);
//        updateUserVersionFields(user, request);
//
//        String rootDir = hmacUtil.sha256(String.valueOf(user.getUuidId()));
//        uploadToMinio(request, rootDir);
//
////        if (GALLERY_DT_2X.equals(request.getCropInfo()) || GALLERY_MB_2X.equals(request.getCropInfo())) {
////
////            String context = GALLERY_DT_2X.equals(request.getCropInfo()) ? "galleryBlurredDt2x" : "galleryBlurredMb2x";
////            uploadBlurredToMinio(request, user.getUuidId(), rootDir, context);
////        }
//
//        clearCache(user.getUuidId());
//
//        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
//    }
//
//    private boolean isPhotoLimitReached(User user, FileUploadRequest request) {
//
//        if (user.getUserPhotos().size() < userMaxPhotos) {
//
//            return false;
//        }
//
//        // Если лимит достигнут, то здесь проверяем, продолжение ли это загрузки последнего фото
//        // или начало загрузки нового. Если новое, то вернём true - лимит достигнут
//        return user.getUserPhotos().stream()
//                .map(UserPhoto::getDir)
//                .noneMatch(request.getDir()::equals);
//    }
//
//    private String calculatePhotoHash(MultipartFile file) {
//
//        long fileSize = file.getSize();
//        if (fileSize < PHOTO_STREAMING_THRESHOLD) {
//
//            return hmacUtil.hmacForPhotoHash(utilService.getBytes(file));
//        } else {
//
//            return hmacUtil.hmacForPhotoHash(utilService.getInputStream(file));
//        }
//    }
//
//    private String sanitizeDescription(String description) {
//
//        return (description == null || description.isBlank()) ? null : description.trim();
//    }
//
//    private void validatePhotoUniqueness(String photoHash, User currentUser) {
//
//        userPhotoRepository.findByPhotoHash(photoHash)
//                .ifPresent(photo -> {
//                    log.warn("Такое фото уже загружено пользователем: {}", photo.getUser().getUuidId());
//                    saveDuplicateData(photo, currentUser);
//                    throw new PhotoAlreadyExistsException();
//                });
//    }
//
//    private void saveDuplicateData(UserPhoto photo, User currentUser) {
//
//        PhotoDuplicate duplicate = new PhotoDuplicate()
//                .setOwnerUser(photo.getUser())
//                .setLoaderUser(currentUser)
//                .setUserPhoto(photo)
//                .setPhotoHash(photo.getPhotoHash())
//                .setUploadedAt(Instant.now());
//
//        photoDuplicateRepository.save(duplicate);
//    }
//
//    private Map<String, String> extractFileMetadata(FileUploadRequest request, String hash) {
//
//        Map<String, String> meta = new HashMap<>();
//        meta.put("dir", request.getDir());
//        meta.put("name", request.getCropInfo());
//        meta.put("ext", WEBP);
//        meta.put("hash", hash);
//        meta.put("description", request.getDescription());
//        return meta;
//    }
//
//    private String getFileExtension(String filename) {
//
//        if (filename == null) return "unknown";
//        int dotIndex = filename.lastIndexOf('.');
//        return (dotIndex > 0 && dotIndex < filename.length() - 1)
//                ? filename.substring(dotIndex + 1).toLowerCase()
//                : "unknown";
//    }
//
//    /**
//     * На каждое фото нарезается несколько кропов под разный контекст.
//     * В базе создается одна запись, в MinIO это несколько файлов (миниатюра, для галереи и т.д.).
//     * Если имя crop - origin, то создаем запись в базе (это первый crop фото), остальные загружаем в MinIO
//     */
//    private void handlePhotoAndDescription(User user, Map<String, String> fileMeta) {
//
//        boolean isFirstPhoto = userPhotoRepository.findFirstByUser(user).isEmpty();
//
//        if (shouldSavePhoto(user, fileMeta)) {
//
//            UserPhoto userPhoto = savePhoto(user, fileMeta, isFirstPhoto);
//            handleDescription(userPhoto.getId(), userPhoto.getDescription());
//
//            // photoVerificationStatus - статус фото для верификации
//            if (user.getPhotoVerificationStatus() != null && user.getPhotoVerificationStatus() == 1) {
//
//                eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());
//                eventPublisher.publishEvent(
//                        new VerificationStatusDtoChangedEvent()
//                                .setUserUuid(user.getUuidId())
//                );
//            }
//
//            if (user.getAvatar().equals(DEFAULT_AVATAR)) {
//
//                user.setAvatar(fileMeta.get("dir"));
//            }
//        }
//    }
//
//    private boolean shouldSavePhoto(User user, Map<String, String> fileMeta) {
//
//        return userPhotoRepository.findByUserAndDir(user, fileMeta.get("dir")).isEmpty()
//                && ORIGIN.equals(fileMeta.get("name"));
//    }
//
//    private UserPhoto savePhoto(User user, Map<String, String> fileMeta, boolean isFirstPhoto) {
//
//        UserPhoto userPhoto = new UserPhoto()
//                .setUser(user)
//                .setDir(fileMeta.get("dir"))
//                .setExtension(fileMeta.get("ext"))
//                .setPhotoHash(fileMeta.get("hash"))
//                .setDescription(fileMeta.get("description"))
//                .setUploadedAt(Instant.now())
//                .setIsAvatar(isFirstPhoto)
//                .setVerified(false)
//                .setStatus(PhotoStatus.PROCESSED)
//                .setFinalStatus(FinalModerationStatus.PENDING);
//
//        return userPhotoRepository.save(userPhoto);
//    }
//
//    private void handleDescription(Long photoId, String description) {
//
//        if (description != null && !description.isBlank()) {
//
//            descriptionModerationService.moderate(photoId, description);
//        }
//    }
//
//    private void updateUserVersionFields(User user, FileUploadRequest request) {
//
//        if (request.getCropInfo().equals(ORIGIN)) {
//
//            user.setProfileVersion(user.getProfileVersion() + 1);
//            user.setPhotoAccessVersion(user.getPhotoAccessVersion() + 1);
//        }
//    }
//
//    private void uploadToMinio(FileUploadRequest request, String rootDir) {
//
//        String webpExtension = "." + WEBP;
//        S3TransferDto dto = new S3TransferDto()
//                .setFileData(utilService.getBytes(request.getUserPic()))
//                .setExtension(webpExtension)
//                .setPath(rootDir + "/" + request.getDir() + "/")
//                .setFileName(request.getCropInfo() + webpExtension)
//                .setBucket(minioProfileBucket);
//
//        storageService.uploadFile(dto);
//    }
//
//    private void uploadBlurredToMinio(FileUploadRequest request, UUID userUuid, String rootDir, String context) {
//        // Создаем размытую версию (JPEG)
//        byte[] originalBytes = utilService.getBytes(request.getUserPic());
//        byte[] blurredBytes = fileServiceUtil.createBlurredImage(originalBytes, 7); // радиус 7
//
//        // Сохраняем как .jpg
//        String jpgExtension = ".jpg";
//        S3TransferDto dto = new S3TransferDto()
//                .setFileData(blurredBytes)
//                .setExtension(jpgExtension)
//                .setPath(rootDir + "/" + request.getDir() + "/")
//                .setFileName(context + jpgExtension)  // galleryBlurredDt2x.jpg
//                .setBucket(minioProfileBucket);
//
//        storageService.uploadFile(dto);
//
//        log.debug("Uploaded blurred JPEG: {} for user {}", context, userUuid);
//    }
//
//    private void clearCache(UUID userUuid) {
//
//        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
//        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
//        userCacheService.evictProfileCache(userUuid);
//    }
//
//    private void validateImage(MultipartFile file) throws IOException {
//
//        initWebPSupport();
//
//        String filename = file.getOriginalFilename();
//        String fileExtension = getFileExtension(filename);
//        String contentType = file.getContentType();
//
//        log.debug("Validating image: {} ({} bytes, extension: {}, content-type: {})",
//                filename, file.getSize(), fileExtension, contentType);
//
//        // Проверка размера файла
//        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
//
//            throw new NotCorrectImageException(
//                    String.format("Размер файла превышает допустимый лимит. Текущий: %.2fMB, максимум: 10MB",
//                            file.getSize() / (1024.0 * 1024.0))
//            );
//        }
//
//        // Чтение и валидация изображения
//        BufferedImage image = readImage(file, fileExtension, contentType);
//
//        if (image == null) {
//
//            logValidationError(file, fileExtension, contentType);
//            throw new NotCorrectImageException(
//                    String.format("Файл не является корректным изображением или поврежден. Формат: %s, MIME: %s",
//                            fileExtension, contentType)
//            );
//        }
//
//        validateImageDimensions(image, filename, fileExtension);
//        log.debug("Image validation passed: {}", filename);
//    }
//
//    private BufferedImage readImage(MultipartFile file, String extension, String contentType) throws IOException {
//        // Пробуем прочитать изображение разными способами
//        try (InputStream is = file.getInputStream()) {
//
//            BufferedImage image = ImageIO.read(is);
//
//            if (image != null) {
//
//                return image;
//            }
//
//            // Если не получилось, пробуем альтернативные методы
//            log.debug("Standard ImageIO.read failed, trying alternative methods");
//
//            // Создаем новый поток для повторной попытки
//            try (InputStream newIs = file.getInputStream()) {
//
//                image = readImageWithReaders(newIs, extension, contentType);
//                if (image != null) {
//
//                    log.debug("Successfully read image with alternative reader");
//                    return image;
//                }
//            }
//
//            // Последняя попытка с сигнатурой файла
//            try (InputStream sigIs = file.getInputStream()) {
//
//                return readImageBySignature(sigIs);
//            }
//        }
//    }
//
//    private BufferedImage readImageWithReaders(InputStream is, String extension, String contentType) {
//        // Пробуем по расширению
//        if (extension != null && !extension.isEmpty()) {
//
//            BufferedImage image = tryReadByFormat(is, extension.toLowerCase());
//            if (image != null) return image;
//        }
//
//        // Пробуем по MIME типу
//        if (contentType != null && !contentType.isEmpty()) {
//
//            BufferedImage image = tryReadByMimeType(is, contentType);
//            if (image != null) return image;
//        }
//
//        // Пробуем все доступные ридеры
//        return tryAllReaders(is);
//    }
//
//    private BufferedImage tryReadByFormat(InputStream is, String format) {
//
//        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName(format);
//        return tryReaders(is, readers);
//    }
//
//    private BufferedImage tryReadByMimeType(InputStream is, String mimeType) {
//
//        Iterator<ImageReader> readers = ImageIO.getImageReadersByMIMEType(mimeType);
//        return tryReaders(is, readers);
//    }
//
//    private BufferedImage tryAllReaders(InputStream is) {
//
//        Iterator<ImageReader> readers = ImageIO.getImageReaders(is);
//        return tryReaders(is, readers);
//    }
//
//    private BufferedImage tryReaders(InputStream is, Iterator<ImageReader> readers) {
//
//        while (readers.hasNext()) {
//
//            ImageReader reader = readers.next();
//            try (ImageInputStream iis = ImageIO.createImageInputStream(is)) {
//
//                reader.setInput(iis);
//                BufferedImage image = reader.read(0);
//                if (image != null) {
//
//                    return image;
//                }
//            } catch (Exception e) {
//
//                log.trace("Reader {} failed: {}", reader.getClass().getSimpleName(), e.getMessage());
//            } finally {
//
//                reader.dispose();
//            }
//        }
//        return null;
//    }
//
//    private BufferedImage readImageBySignature(InputStream is) {
//
//        try {
//
//            // Пытаемся определить формат по сигнатуре и прочитать
//            byte[] header = new byte[12];
//            is.mark(12);
//            int read = is.read(header);
//            is.reset();
//
//            if (read >= 12 && isWebPHeader(header)) {
//
//                return tryReadByFormat(is, "webp");
//            }
//        } catch (Exception e) {
//
//            log.trace("Signature-based reading failed: {}", e.getMessage());
//        }
//        return null;
//    }
//
//    private boolean isWebPHeader(byte[] header) {
//
//        return header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F' &&
//                header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
//    }
//
//    private void validateImageDimensions(BufferedImage image, String filename, String fileExtension) {
//
//        int width = image.getWidth();
//        int height = image.getHeight();
//
//        log.debug("Image read successfully: {}x{} pixels ({}), format: {}",
//                width, height, filename, fileExtension);
//
//        if (width <= 0 || height <= 0) {
//
//            throw new NotCorrectImageException("Некорректные размеры изображения");
//        }
//
//        // Проверка максимального размера стороны
//        int maxSide = Math.max(width, height);
//        if (maxSide > MAX_IMAGE_DIMENSION) {
//
//            throw new NotCorrectImageException(
//                    String.format("Размер изображения превышает допустимые значения. " +
//                            "Текущий размер: %dx%d, максимальная сторона: 4000px", width, height)
//            );
//        }
//
//        // Проверка соотношения сторон
//        float ratio = (float) width / height;
//        if (ratio < MIN_ASPECT_RATIO || ratio > MAX_ASPECT_RATIO) {
//
//            throw new NotCorrectImageException(
//                    String.format("Некорректное соотношение сторон: %.2f. " +
//                            "Допустимо от %.1f до %.1f", ratio, MIN_ASPECT_RATIO, MAX_ASPECT_RATIO)
//            );
//        }
//    }
//
//    private void logValidationError(MultipartFile file, String extension, String contentType) throws IOException {
//
//        log.error("Failed to read image: {} (extension: {}, content-type: {})",
//                file.getOriginalFilename(), extension, contentType);
//
//        // Диагностика WebP
//        if ("webp".equalsIgnoreCase(extension) || "image/webp".equals(contentType)) {
//
//            boolean hasWebpReader = ImageIO.getImageReadersByFormatName("webp").hasNext() ||
//                    ImageIO.getImageReadersByMIMEType("image/webp").hasNext();
//            log.error("WebP readers available: {}", hasWebpReader);
//
//            boolean isWebpFile = isWebPFile(file);
//            log.error("File has WebP signature: {}", isWebpFile);
//        }
//
//        // Логируем заголовок файла
//        String fileHeader = getFileHeader(file);
//        log.error("First 16 bytes of file: {}", fileHeader);
//        log.error("Available formats: {}", String.join(", ", ImageIO.getReaderFormatNames()));
//    }
//
//    private boolean isWebPFile(MultipartFile file) throws IOException {
//
//        try (InputStream is = file.getInputStream()) {
//
//            byte[] header = new byte[12];
//            int read = is.read(header);
//            return read >= 12 && isWebPHeader(header);
//        }
//    }
//
//    private String getFileHeader(MultipartFile file) throws IOException {
//
//        try (InputStream is = file.getInputStream()) {
//
//            byte[] header = new byte[16];
//            int read = is.read(header);
//            if (read > 0) {
//                return bytesToHex(header);
//            }
//            return "empty";
//        }
//    }
//
//    private String bytesToHex(byte[] bytes) {
//
//        StringBuilder sb = new StringBuilder();
//        for (byte b : bytes) {
//
//            sb.append(String.format("%02x", b));
//        }
//        return sb.toString();
//    }
//
//    private void initWebPSupport() {
//
//        if (webPInitialized) return;
//
//        synchronized (FileServiceImpl.class) {
//            if (webPInitialized) return;
//
//            try {
//
//                ImageIO.scanForPlugins();
//                log.info("WebP support initialized. Available formats: {}",
//                        String.join(", ", ImageIO.getReaderFormatNames()));
//                webPInitialized = true;
//            } catch (Exception e) {
//
//                log.error("Failed to initialize WebP support", e);
//            }
//        }
//    }
//
//    private static volatile boolean webPInitialized = false;
//}