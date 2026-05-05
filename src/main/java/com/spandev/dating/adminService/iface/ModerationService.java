package com.spandev.dating.adminService.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.ModerationResult;
import com.spandev.dating.dto.moderation.PendingTextDto;
import com.spandev.dating.entity.User;

import java.util.Map;

public interface ModerationService {

    ModerationResult moderate(Long userId, String fieldName, String content);

    Map<String, ModerationResult> moderateBatch(Long userId, Map<String, String> fields);

    ServerResponse<Integer> getCntItemsToModerate();

    ServerResponse<PendingTextDto> getTextToModerate(User currentUser);

    void approveText(PendingTextDto text);
}
