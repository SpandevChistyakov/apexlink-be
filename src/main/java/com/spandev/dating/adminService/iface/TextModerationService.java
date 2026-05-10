package com.spandev.dating.adminService.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.ModerationResult;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.entity.User;

import java.util.Map;

public interface TextModerationService {

    ModerationResult moderate(Long userId, String fieldName, String content);

    Map<String, ModerationResult> moderateBatch(Long userId, Map<String, String> fields);

    ServerResponse<Integer> getCntItemsToModerate();

    ServerResponse<PendingItemDto> getTextToModerate(User currentUser);

    void handleModerateText(User currentUser, PendingItemDto text, String decision);

    void revokeLastDecision(PendingItemDto text);
}
