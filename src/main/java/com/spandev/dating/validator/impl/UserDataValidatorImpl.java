package com.spandev.dating.validator.impl;

import com.spandev.dating.dto.ProcessPhotoDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.exception.common.ActionNotAllowedException;
import com.spandev.dating.exception.photo.ModerationNeededException;
import com.spandev.dating.exception.photo.PhotoAlreadyMainException;
import com.spandev.dating.exception.photo.PhotoNotFoundException;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.validator.iface.UserDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDataValidatorImpl implements UserDataValidator {

    private final UserPhotoRepository userPhotoRepository;

    @Override
    @Transactional(readOnly = true)
    public ProcessPhotoDto validateSetMainPhotoPermission(UUID userUuid, User currentUser, Long photoId) {

        ProcessPhotoDto photoDto = new ProcessPhotoDto();

        if (!userUuid.equals(currentUser.getUuidId())) {

            log.warn("Попытка изменить главное фото. ЗАПРЕЩЕНО! Инициатор: {}. ID фото: {}", currentUser.getUuidId(), photoId);
            throw new ActionNotAllowedException("Попытка изменить главное фото. ЗАПРЕЩЕНО! Инициатор: "
                    + currentUser.getUuidId() + ". ID фото " + photoId);
        }

        Optional<UserPhoto> main = userPhotoRepository.findByUserAndDir(currentUser, currentUser.getAvatar());
        Optional<UserPhoto> candidate = userPhotoRepository.findByUserAndId(currentUser, photoId);

        if (main.isEmpty() || candidate.isEmpty()) {

            throw new PhotoNotFoundException("Не могу найти фото");
        }

        UserPhoto candidatePhoto = candidate.get();
        if(!FinalModerationStatus.APPROVED.equals(candidatePhoto.getFinalStatus())){

            throw new ModerationNeededException("Фото не может быть назначено главным. Необходима модерация");
        }

        if (Objects.equals(main.get().getId(), candidate.get().getId())) {

            throw new PhotoAlreadyMainException("Фото уже является главным");
        }

        photoDto
                .setMain(main.get())
                .setCandidate(candidate.get());

        return photoDto;
    }

}

