package com.spandev.dating.adminService.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.moderation.photo.BlockPhotoDto;
import com.spandev.dating.dto.moderation.photo.PhotoResult;
import com.spandev.dating.entity.User;

public interface PhotoModerationService {

    PhotoResult moderate(Long photoId, byte[] content);

    ServerResponse<Integer> getCntItemsToModerate();

    ServerResponse<PendingItemDto> getPhotoToModerate(User currentUser);

    void handleModeratePhoto(User currentUser, PendingItemDto itemDto, String decision);

    void revokeLastDecision(PendingItemDto itemDto);

    void blockPhoto(BlockPhotoDto blockPhotoDto, User currentUser);

    void unblockPhoto(Long id, User currentUser);
}
