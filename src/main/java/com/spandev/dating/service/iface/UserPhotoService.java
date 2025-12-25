package com.spandev.dating.service.iface;

import com.spandev.dating.dto.PhotoDescriptionDto;
import com.spandev.dating.entity.User;

import java.util.UUID;

public interface UserPhotoService {

    void setMainPhoto(UUID userUuid, User currentUser, Long photoId);

    void deletePhoto(UUID userUuid, User currentUser, Long photoId);

    void updatePhotoDescription(User currentUser, PhotoDescriptionDto descriptionDto);
}
