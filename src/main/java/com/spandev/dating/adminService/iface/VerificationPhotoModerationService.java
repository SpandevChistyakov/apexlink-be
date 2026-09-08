package com.spandev.dating.adminService.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.entity.User;

public interface VerificationPhotoModerationService {

    ServerResponse<PendingItemDto> getPhotoToModerate(User currentUser);

    void handleModeratePhoto(User currentUser, PendingItemDto itemDto);
}
