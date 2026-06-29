package com.spandev.dating.adminService.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionResult;
import com.spandev.dating.dto.moderation.photoDescription.ProcessDescriptionDto;
import com.spandev.dating.entity.User;

public interface PhotoDescriptionModerationService {

    DescriptionResult moderate(Long userPhotoId, String content);

    ServerResponse<Integer> getCntItemsToModerate();

    ServerResponse<PendingItemDto> getDescriptionToModerate(User currentUser);

    void handleModerateDescription(User currentUser, PendingItemDto text, String decision);

    void revokeLastDecision(PendingItemDto text);

    ServerResponse<Void> processDescription(ProcessDescriptionDto request, User currentUser);
}
