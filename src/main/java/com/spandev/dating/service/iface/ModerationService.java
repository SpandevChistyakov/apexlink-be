package com.spandev.dating.service.iface;

import com.spandev.dating.dto.moderation.ModerationResult;

import java.util.Map;

public interface ModerationService {

    ModerationResult moderate(Long userId, String fieldName, String content);

    Map<String, ModerationResult> moderateBatch(Long userId, Map<String, String> fields);
}
