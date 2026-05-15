package com.spandev.dating.adminService.util;

import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceUtil {

    public FinalModerationStatus getFinalStatus(AiModerationVerdict verdict) {

        // CLEAN -> APPROVED
        // REJECTED -> REJECTED
        // SUSPICIOUS -> PENDING
        return switch (verdict) {
            case CLEAN -> FinalModerationStatus.APPROVED;
            case REJECTED -> FinalModerationStatus.REJECTED;
            case SUSPICIOUS -> FinalModerationStatus.PENDING;
        };
    }
}
