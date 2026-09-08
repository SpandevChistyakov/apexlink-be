package com.spandev.dating.service.iface;

import com.spandev.dating.dto.PhotoDescriptionDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;

import java.util.UUID;

public interface UserPhotoService {

    void setMainPhoto(UUID userUuid, User currentUser, Long photoId);

    void deletePhoto(UUID userUuid, User currentUser, Long photoId);

    void changeMainPhoto(User user, String operation);

    ServerResponse<PhotoDescriptionDto> updatePhotoDescription(User currentUser, PhotoDescriptionDto descriptionDto);
}
