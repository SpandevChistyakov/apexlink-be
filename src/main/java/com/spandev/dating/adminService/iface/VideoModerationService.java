package com.spandev.dating.adminService.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.moderation.video.ProcessVideoDto;
import com.spandev.dating.dto.moderation.video.VideoResult;
import com.spandev.dating.entity.User;

public interface VideoModerationService {

    VideoResult moderate(Long videoId, byte[] content);

    ServerResponse<Integer> getCntItemsToModerate();

    ServerResponse<PendingItemDto> getVideoToModerate(User currentUser);

    void handleModerateVideo(User currentUser, PendingItemDto itemDto, String decision);

    void revokeLastDecision(PendingItemDto itemDto);

    ServerResponse<Void> processVideo(ProcessVideoDto request, User currentUser);
}
