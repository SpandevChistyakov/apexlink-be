package com.spandev.dating.service.impl;

import com.spandev.dating.dto.S3TransferDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserVerificationPhoto;
import com.spandev.dating.events.NewVerificationPhotoEvent;
import com.spandev.dating.exception.common.ActionNotGrantedException;
import com.spandev.dating.exception.photo.NotCorrectImageException;
import com.spandev.dating.exception.photo.PhotoAlreadyExistsException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.VerificationPhotoRepository;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.VerificationPhotoService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.UtilService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.Iterator;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.WEBP;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationPhotoServiceImpl implements VerificationPhotoService {

    private final VerificationPhotoRepository verificationPhotoRepository;

    private final UserRepository userRepository;

    private final HmacUtil hmacUtil;

    private final UtilService utilService;

    private final S3StorageService storageService;

    private final ApplicationEventPublisher eventPublisher;

    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024L * 1024L;

    @Value("${app.minio.user.verification_photos.bucket}")
    private String minioVerificationPhotosBucket;

    @Override
    @Transactional
    public void uploadPhoto(MultipartFile multipartFile, User currentUser) {

        // в тестовой версии 3 -> rejected
        if (currentUser.getPhotoVerificationStatus() != null && currentUser.getPhotoVerificationStatus() != 3) {

            throw new ActionNotGrantedException();
        }

        try {

            validateImage(multipartFile);

            String rootDir = hmacUtil.sha256(String.valueOf(currentUser.getUuidId()));
            uploadToMinio(multipartFile, rootDir, currentUser.getUuidId());

            String photoHash = hmacUtil.hmacForPhotoHash(utilService.getBytes(multipartFile));
            verificationPhotoRepository.save(
                    new UserVerificationPhoto()
                            .setUser(currentUser)
                            .setDir(rootDir)
                            .setExtension(WEBP)
                            .setPhotoHash(photoHash)
                            .setUploadedAt(Instant.now())
            );

            User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseThrow(UserNotFoundException::new);
            // в тестовой версии 2 -> pending
            user.setPhotoVerificationStatus(2);
            eventPublisher.publishEvent(new NewVerificationPhotoEvent());

        } catch (PhotoAlreadyExistsException | IOException e) {

            log.error("Ошибка при валидации файла: {}", e.getMessage(), e);
        }
    }

    private void uploadToMinio(MultipartFile multipartFile, String rootDir, UUID userUuid) {

        String webpExtension = "." + WEBP;
        S3TransferDto dto = new S3TransferDto()
                .setFileData(utilService.getBytes(multipartFile))
                .setExtension(webpExtension)
                .setPath(rootDir + "/")
                .setFileName("verification_" + userUuid + webpExtension)
                .setBucket(minioVerificationPhotosBucket);

        storageService.uploadFile(dto);
    }

    private void validateImage(MultipartFile file) throws IOException {

        initWebPSupport();

        String filename = file.getOriginalFilename();
        String fileExtension = getFileExtension(filename);
        String contentType = file.getContentType();

        log.debug("Validating image: {} ({} bytes, extension: {}, content-type: {})",
                filename, file.getSize(), fileExtension, contentType);

        // Проверка размера файла
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {

            throw new NotCorrectImageException(
                    String.format("Размер файла превышает допустимый лимит. Текущий: %.2fMB, максимум: 5MB",
                            file.getSize() / (1024.0 * 1024.0))
            );
        }

        // Чтение и валидация изображения
        BufferedImage image = readImage(file, fileExtension, contentType);

        if (image == null) {

            throw new NotCorrectImageException(
                    String.format("Файл не является корректным изображением или поврежден. Формат: %s, MIME: %s",
                            fileExtension, contentType)
            );
        }

        validateImageDimensions(image, filename, fileExtension);
        log.debug("Image validation passed: {}", filename);
    }

    private String getFileExtension(String filename) {

        if (filename == null) return "unknown";
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex > 0 && dotIndex < filename.length() - 1)
                ? filename.substring(dotIndex + 1).toLowerCase()
                : "unknown";
    }

    private void initWebPSupport() {

        if (webPInitialized) return;

        synchronized (VerificationPhotoServiceImpl.class) {
            if (webPInitialized) return;

            try {

                ImageIO.scanForPlugins();
                log.info("WebP support initialized. Available formats: {}",
                        String.join(", ", ImageIO.getReaderFormatNames()));
                webPInitialized = true;
            } catch (Exception e) {

                log.error("Failed to initialize WebP support", e);
            }
        }
    }

    private void validateImageDimensions(BufferedImage image, String filename, String fileExtension) {

        int width = image.getWidth();
        int height = image.getHeight();

        log.debug("Image read successfully: {}x{} pixels ({}), format: {}",
                width, height, filename, fileExtension);

        if (width <= 0 || height <= 0) {

            throw new NotCorrectImageException("Некорректные размеры изображения");
        }

        // Проверка максимального размера стороны
        int maxSide = Math.max(width, height);
        if (maxSide > 4000) {

            throw new NotCorrectImageException(
                    String.format("Размер изображения превышает допустимые значения. " +
                            "Текущий размер: %dx%d, максимальная сторона: 4000px", width, height)
            );
        }
    }

    private BufferedImage readImage(MultipartFile file, String extension, String contentType) throws IOException {
        // Пробуем прочитать изображение разными способами
        try (InputStream is = file.getInputStream()) {

            BufferedImage image = ImageIO.read(is);

            if (image != null) {

                return image;
            }

            // Если не получилось, пробуем альтернативные методы
            log.debug("Standard ImageIO.read failed, trying alternative methods");

            // Создаем новый поток для повторной попытки
            try (InputStream newIs = file.getInputStream()) {

                image = readImageWithReaders(newIs, extension, contentType);
                if (image != null) {

                    log.debug("Successfully read image with alternative reader");
                    return image;
                }
            }

            // Последняя попытка с сигнатурой файла
            try (InputStream sigIs = file.getInputStream()) {

                return readImageBySignature(sigIs);
            }
        }
    }

    private BufferedImage readImageWithReaders(InputStream is, String extension, String contentType) {
        // Пробуем по расширению
        if (extension != null && !extension.isEmpty()) {

            BufferedImage image = tryReadByFormat(is, extension.toLowerCase());
            if (image != null) return image;
        }

        // Пробуем по MIME типу
        if (contentType != null && !contentType.isEmpty()) {

            BufferedImage image = tryReadByMimeType(is, contentType);
            if (image != null) return image;
        }

        // Пробуем все доступные ридеры
        return tryAllReaders(is);
    }

    private BufferedImage tryReadByFormat(InputStream is, String format) {

        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName(format);
        return tryReaders(is, readers);
    }

    private BufferedImage tryReadByMimeType(InputStream is, String mimeType) {

        Iterator<ImageReader> readers = ImageIO.getImageReadersByMIMEType(mimeType);
        return tryReaders(is, readers);
    }

    private BufferedImage tryAllReaders(InputStream is) {

        Iterator<ImageReader> readers = ImageIO.getImageReaders(is);
        return tryReaders(is, readers);
    }

    private BufferedImage tryReaders(InputStream is, Iterator<ImageReader> readers) {

        while (readers.hasNext()) {

            ImageReader reader = readers.next();
            try (ImageInputStream iis = ImageIO.createImageInputStream(is)) {

                reader.setInput(iis);
                BufferedImage image = reader.read(0);
                if (image != null) {

                    return image;
                }
            } catch (Exception e) {

                log.trace("Reader {} failed: {}", reader.getClass().getSimpleName(), e.getMessage());
            } finally {

                reader.dispose();
            }
        }
        return null;
    }

    private BufferedImage readImageBySignature(InputStream is) {

        try {

            // Пытаемся определить формат по сигнатуре и прочитать
            byte[] header = new byte[12];
            is.mark(12);
            int read = is.read(header);
            is.reset();

            if (read >= 12 && isWebPHeader(header)) {

                return tryReadByFormat(is, "webp");
            }
        } catch (Exception e) {

            log.trace("Signature-based reading failed: {}", e.getMessage());
        }
        return null;
    }

    private boolean isWebPHeader(byte[] header) {

        return header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F' &&
                header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
    }

    private static volatile boolean webPInitialized = false;
}