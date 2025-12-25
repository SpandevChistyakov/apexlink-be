package com.spandev.dating.validator.iface;

import com.spandev.dating.dto.ProcessPhotoDto;
import com.spandev.dating.entity.User;

import java.util.UUID;

public interface UserDataValidator {

    ProcessPhotoDto validateSetMainPhotoPermission(UUID userUuid, User currentUser, Long photoId);
}
