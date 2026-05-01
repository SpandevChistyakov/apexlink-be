package com.spandev.dating.service.impl;

import com.spandev.dating.dto.moderation.*;
import com.spandev.dating.entity.Moderation;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.UserField;
import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.feign.ModerationClient;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.ModerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModerationServiceImpl implements ModerationService {

    private final ModerationClient client;

    private final ModerationRepository moderationRepository;

    private final UserRepository userRepository;

    /**
     * Модерирует одно поле. Возвращает ModerationResult.
     */
    @Override
    @Transactional
    public ModerationResult moderate(Long userId, String fieldName, String content) {

        SingleTextRequest request = new SingleTextRequest(userId, fieldName, content);
        SingleResponse response = client.moderateSingle(request);
        ModerationResult result = response.result();

        saveModerationRecord(result, content);

        return result;
    }

    /**
     * Модерирует несколько полей одним запросом.
     * Возвращает Map<fieldName, ModerationResult>.
     */
    @Override
    @Transactional
    public Map<String, ModerationResult> moderateBatch(Long userId, Map<String, String> fields) {

        List<SingleTextRequest> requestFields = fields.entrySet().stream()
                .map(e -> new SingleTextRequest(userId, e.getKey(), e.getValue()))
                .toList();

        BatchTextRequest batchRequest = new BatchTextRequest(userId, requestFields);
        BatchResponse response = client.moderateBatch(batchRequest);

        List<Moderation> records = new ArrayList<>();
        for (ModerationResult result : response.results()) {

            String content = fields.get(result.fieldName());

            UserField field = UserField.fromSnakeName(result.fieldName());
            Moderation record = moderationRepository
                    .findByUserIdAndFieldName(userId, field)
                    .orElseGet(Moderation::new);

            AiModerationVerdict moderationVerdict = AiModerationVerdict.fromCode(result.aiVerdict());

            FinalModerationStatus finalStatus = getFinalStatus(result);
            // TODO Здесь нужно собирать FinalModerationStatus.PENDING и отправлять уведомление модераторам о необходимости проверки
            record
                    .setUser(getUser(userId))
                    .setFieldName(UserField.fromSnakeName(result.fieldName()))
                    .setContentHash(sha256(content))
                    .setAiVerdict(moderationVerdict)
                    .setAiScore(BigDecimal.valueOf(result.aiScore()))
                    .setAiCheckedAt(Instant.now())
                    .setHumanVerdict(null)
                    .setHumanCheckedAt(null)
                    .setHumanModerator(null)
                    .setFinalStatus(finalStatus);

            records.add(record);
        }

        moderationRepository.saveAll(records);

        return response.results().stream()
                .collect(Collectors.toMap(ModerationResult::fieldName, r -> r));
    }

    private void saveModerationRecord(ModerationResult result, String content) {

        Moderation record = getModerationRecord(result, content);
        FinalModerationStatus finalStatus = getFinalStatus(result);

        record
                .setHumanVerdict(null)
                .setHumanCheckedAt(null)
                .setHumanModerator(null)
                .setAppealStatus(null)
                .setFinalStatus(finalStatus);

        moderationRepository.save(record);
    }

    private FinalModerationStatus getFinalStatus(ModerationResult result) {

        AiModerationVerdict verdict = AiModerationVerdict.fromCode(result.aiVerdict());

        // CLEAN -> APPROVED
        // REJECTED -> REJECTED
        // SUSPICIOUS -> PENDING
        return
                verdict.equals(AiModerationVerdict.CLEAN) ?
                        FinalModerationStatus.APPROVED :
                        verdict.equals(AiModerationVerdict.REJECTED) ?
                        FinalModerationStatus.REJECTED : FinalModerationStatus.PENDING;
    }

    private Moderation getModerationRecord(ModerationResult result, String content) {

        UserField field = UserField.fromSnakeName(result.fieldName());
        Moderation record = moderationRepository
                .findByUserIdAndFieldName(result.userId(), field)
                .orElseGet(Moderation::new);

        record
                .setUser(getUser(result.userId()))
                .setFieldName(UserField.fromSnakeName(result.fieldName()))
                .setContentHash(sha256(content))
                .setAiVerdict(AiModerationVerdict.fromCode(result.aiVerdict()))
                .setAiScore(BigDecimal.valueOf(result.aiScore()))
                .setAiCheckedAt(Instant.now());

        return record;
    }

    private User getUser(Long userId) {

        return userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    }

    private String sha256(String content) {

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}