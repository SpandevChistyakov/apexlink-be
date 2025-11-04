package com.spandev.dating.service.impl;

import com.spandev.dating.dto.MinioTransferDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.GetBytesException;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.FileService;
import com.spandev.dating.service.iface.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final UserRepository userRepository;

    private final MinioService minioService;

    private final UserPhotoRepository userPhotoRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Value("${minio.profile.bucket}")
    private String minioProfileBucket;

    @Value("${user.photos}")
    private String userPhotosPath;

    @Override
    @Transactional
    public HttpStatus uploadFile(MultipartFile multipartFile) {

        Map<String, String> fileMeta = getFileMeta(multipartFile);

        User currentUser = findCurrentUser();

        saveUserPhoto(currentUser, fileMeta);

        saveLocal(multipartFile, currentUser.getId(), fileMeta);

        MinioTransferDto dto = buildDto(multipartFile, currentUser.getId());

        minioService.uploadFile(dto);
        applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(currentUser.getId()));

        return HttpStatus.OK;
    }

    private Map<String, String> getFileMeta(MultipartFile multipartFile) {

        Map<String, String> meta = new HashMap<>();

        String dir = Objects.requireNonNull(multipartFile.getOriginalFilename()).split("__")[0];
        String[] fileNameParts = Objects.requireNonNull(multipartFile.getOriginalFilename()).split("__")[1].split("\\.");
        String fileName = fileNameParts[0];
        String ext = fileNameParts[1];

        meta.put("dir", dir);
        meta.put("name", fileName);
        meta.put("ext", ext);

        return meta;
    }

    private void saveLocal(MultipartFile multipartFile, Long currentUserId, Map<String, String> fileMeta) {

        String filePath = fileMeta.get("dir") + "/" + fileMeta.get("name") + "." + fileMeta.get("ext");

        try {
            Path userDir = Paths.get("static", "user-photos", String.valueOf(currentUserId)).toAbsolutePath().normalize();

            // Собираем целевой путь и нормализуем
            Path target = userDir.resolve(filePath).toAbsolutePath().normalize();

            // Защита от path traversal: результат должен лежать внутри userDir
            if (!target.startsWith(userDir)) {
                log.warn("Attempt to save file outside user directory: picName='{}', userDir='{}', resolved='{}'",
                        filePath, userDir, target);
                throw new IllegalArgumentException("Invalid file name");
            }

            // Создаем родительские директории файла, если их нет
            Path parent = target.getParent();
            if (parent != null && Files.notExists(parent)) {
                Files.createDirectories(parent);
            }

            // Копируем поток, перезаписывая при необходимости
            try (InputStream input = multipartFile.getInputStream()) {
                Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
            }

            log.info("File saved locally at {}", target);
        } catch (IOException e) {
            log.error("Failed to save file locally", e);
            throw new RuntimeException("Failed to save file locally", e);
        }
    }

    private String getExtension(MultipartFile multipartFile) {

        String extension = Objects.requireNonNull(multipartFile.getContentType()).split("/")[1];

        if (extension.equals("webp") || extension.equals("jpg") || extension.equals("png")) {

            return "." + extension;
        }

        return ".jpg";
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
                    .setUploadedAt(LocalDateTime.now())
                    .setIsAvatar(userPhotoList.isEmpty());

            userPhotoRepository.save(userPhoto);
        }
    }

    private User findCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String login = ((User) (authentication.getPrincipal())).getLogin();

        Optional<User> mbUser = userRepository.findByLogin(login);

        if (mbUser.isEmpty()) {

            throw new NoSuchElementException("Не могу найти пользователя");
        }

        return mbUser.get();
    }

    private MinioTransferDto buildDto(MultipartFile multipartFile, Long userId) {

        String extension = getExtension(multipartFile);

        String[] parts = Objects.requireNonNull(multipartFile.getOriginalFilename()).split("__");

        log.info("Хочу создать MinioTransferDto");

        MinioTransferDto dto =
                new MinioTransferDto()
                        .setFileData(getBytes(multipartFile))
                        .setExtension(extension)
                        .setPath(userId.toString() + "/" + parts[0] + "/")
                        .setFileName(parts[1])
                        .setBucket(minioProfileBucket);

        log.info("MinioTransferDto создал. Ext: {}, path: {}, fileName: {}", dto.getExtension(), dto.getPath(), dto.getFileName());

        return dto;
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
