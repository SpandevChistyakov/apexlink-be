package com.spandev.dating.service.util;

import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.enums.moderation.BlockPhotoDescriptionReason;
import com.spandev.dating.enums.moderation.BlockPhotoReason;
import com.spandev.dating.enums.moderation.BlockTextReason;
import com.spandev.dating.enums.moderation.BlockVideoReason;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlockDataMapper {

    public String getBlockReasonDescription(NotificationType type, Integer reasonId) {

        return switch (type) {
            case TEXT_ABOUT_ME_REJECTED, TEXT_ABOUT_PARTNER_REJECTED ->
                    BlockTextReason.fromId(reasonId).getDescription();
            case PHOTO_REJECTED -> BlockPhotoReason.fromId(reasonId).getDescription();
            case PHOTO_DESCRIPTION_REJECTED -> BlockPhotoDescriptionReason.fromId(reasonId).getDescription();
            case VIDEO_REJECTED -> BlockVideoReason.fromId(reasonId).getDescription();
            case PROFILE_BLOCKED_BAN,
                 PROFILE_BLOCKED_3,
                 PROFILE_BLOCKED_7,
                 PROFILE_BLOCKED_21 -> DeletionReason.fromId(reasonId).toString();
            default -> null;
        };
    }
}
