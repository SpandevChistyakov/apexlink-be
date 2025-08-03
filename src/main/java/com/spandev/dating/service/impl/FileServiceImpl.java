package com.spandev.dating.service.impl;

import com.spandev.dating.dto.MinioTransferDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.UtilService;
import com.spandev.dating.service.iface.FileService;
import com.spandev.dating.service.iface.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final UserRepository userRepository;

    private final MinioService minioService;

    private final UtilService utilService;

    private final UserPhotoRepository userPhotoRepository;

    @Value("${minio.profile.bucket}")
    private String minioProfileBucket;

    @Value("${user.photos}")
    private String userPhotosPath;

    @Override
    @Transactional
    public HttpStatus uploadFile(MultipartFile multipartFile) {

        User currentUser = findCurrentUser();

        UUID photoId = utilService.getUuid();
        String picName = photoId + getExtension(multipartFile);

        saveUserPhoto(currentUser, picName);

        saveLocal(multipartFile, currentUser.getId(), picName);

        MinioTransferDto dto = buildDto(multipartFile, currentUser.getId(), photoId);

        minioService.uploadFile(dto);

        return HttpStatus.OK;
    }

    private void saveLocal(MultipartFile multipartFile, Long currentUserId, String picName) {
        try {
            Path userDir = Paths.get("user-photos", String.valueOf(currentUserId));
            if (Files.notExists(userDir)) {
                Files.createDirectories(userDir);
            }
            Path filePath = userDir.resolve(picName);
            try (InputStream input = multipartFile.getInputStream()) {
                Files.copy(input, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("File saved locally at {}", filePath.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to save file locally", e);
            throw new RuntimeException("Failed to save file locally", e);
        }
    }

    private String getExtension(MultipartFile multipartFile) {

        String extension = Objects.requireNonNull(multipartFile.getContentType()).split("/")[1];

        if (extension.equals("jpeg") || extension.equals("jpg") || extension.equals("png")) {

            return "." + extension;
        }

        return ".jpg";
    }

    private void saveUserPhoto(User currentUser, String picName) {

        // если фото нет, то загружаемую помечаю как аватар
        Optional<UserPhoto> userPhoto = userPhotoRepository.findFirstByUser(currentUser);

        UserPhoto up = buildUserPhoto(currentUser, picName);
        up.setIsAvatar(userPhoto.isEmpty());

        if (userPhoto.isEmpty()) {

            currentUser.setAvatar(picName);
        }

        userPhotoRepository.save(up);
    }

    private UserPhoto buildUserPhoto(User user, String picName) {

        return new UserPhoto()
                .setUser(user)
                .setFileKey(picName)
                .setUploadedAt(LocalDateTime.now());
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

    private MinioTransferDto buildDto(MultipartFile multipartFile, Long userId, UUID photoId) {

        String extension = getExtension(multipartFile);

        MinioTransferDto dto =
                new MinioTransferDto()
                        .setFileData(getBytes(multipartFile))
                        .setExtension(extension)
                        .setPath(userId.toString())
                        .setFileName(photoId.toString())
                        .setBucket(minioProfileBucket);

        return dto;
    }

    private byte[] getBytes(MultipartFile multipartFile) {

        byte[] bytes = null;
        try {
            bytes = multipartFile.getBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return bytes;
    }
}
