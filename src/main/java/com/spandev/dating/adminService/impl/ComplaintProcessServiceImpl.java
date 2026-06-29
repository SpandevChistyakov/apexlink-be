package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.ComplaintProcessService;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.ChangeFieldStatusDto;
import com.spandev.dating.entity.Moderation;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.moderation.ContentOperation;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import com.spandev.dating.exception.moderation.ModerationNotFoundException;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintProcessServiceImpl implements ComplaintProcessService {

    private final ModerationRepository moderationRepository;

    private final HmacUtil hmacUtil;

    private final UserCacheService userCacheService;

    @Override
    @Transactional
    public ServerResponse<Void> changeFieldStatus(User currentUser, ChangeFieldStatusDto changeFieldStatusDto) {

        if (changeFieldStatusDto.getField() == null ||
                changeFieldStatusDto.getOperation() == null ||
                changeFieldStatusDto.getText() == null) {

            log.error("All fields required");
            throw new IllegalArgumentException();
        }

        Moderation moderation = moderationRepository.findByUserUuidIdAndFieldName(
                changeFieldStatusDto.getUserUuid(),
                changeFieldStatusDto.getField()
        ).orElseThrow(ModerationNotFoundException::new);

        String textHash = hmacUtil.sha256(changeFieldStatusDto.getText());
        if (!moderation.getContentHash().equals(textHash)) {

            log.warn("Text changed for moderation {}: expected {}, actual {}",
                    moderation.getId(), moderation.getContentHash(), textHash);
            return new ServerResponse<Void>().setStatus(Status.TEXT_CHANGED);
        }

        FinalModerationStatus finalStatus =
                changeFieldStatusDto.getOperation().equals(ContentOperation.BLOCK) ?
                        FinalModerationStatus.REJECTED : FinalModerationStatus.APPROVED;

        HumanModerationVerdict verdict =
                changeFieldStatusDto.getOperation().equals(ContentOperation.BLOCK) ?
                        HumanModerationVerdict.REJECTED : HumanModerationVerdict.APPROVED;

        moderation
                .setHumanModerator(currentUser)
                .setHumanVerdict(verdict)
                .setHumanCheckedAt(Instant.now())
                .setFinalStatus(finalStatus);

        String key = FIELDS_MODERATION_STATS + changeFieldStatusDto.getUserUuid();
        userCacheService.deleteByKeyFromRedisTemplate(key);
        userCacheService.evictProfileCache(changeFieldStatusDto.getUserUuid());

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }
}
