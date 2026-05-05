package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.ModerationService;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.*;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.Moderation;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.UserField;
import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import com.spandev.dating.events.PendingTextsCountChangedEvent;
import com.spandev.dating.events.TextModeratedEvent;
import com.spandev.dating.exception.moderation.ModerationNotFoundException;
import com.spandev.dating.exception.moderation.TextChangedException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.feign.ModerationClient;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModerationServiceImpl implements ModerationService {

    private final ModerationClient client;

    private final ModerationRepository moderationRepository;

    private final UserRepository userRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final UserCacheService userCacheService;

    /**
     * Модерирует одно поле. Возвращает ModerationResult.
     */
    @Override
    @Transactional
    public ModerationResult moderate(Long userId, String fieldName, String content) {

        if (content.isBlank()) {
            handleEmptyContent(userId, fieldName, content);
            eventPublisher.publishEvent(new PendingTextsCountChangedEvent());
            return null;
        }

        SingleTextRequest request = new SingleTextRequest(userId, fieldName, content);
        SingleResponse response = client.moderateSingle(request);
        ModerationResult result = response.result();

        saveModerationRecord(result, content);
        eventPublisher.publishEvent(new PendingTextsCountChangedEvent());

        return result;
    }

    private void handleEmptyContent(Long userId, String fieldName, String content) {

        if (content.isBlank()) {

            UserField field = mapUserField(fieldName);
            moderationRepository.deleteByUserIdAndFieldName(userId, field);
        }
    }

    private UserField mapUserField(String fieldName) {

        return switch (fieldName) {
            case "about_me" -> UserField.ABOUT_ME;
            case "about_partner" -> UserField.ABOUT_PARTNER;
            case "hobbies" -> UserField.HOBBIES;
            case "weekend_ideal" -> UserField.WEEKEND_IDEAL;
            case "cultural_taste" -> UserField.CULTURAL_TASTE;
            case "current_dream" -> UserField.CURRENT_DREAM;
            case "work_passion" -> UserField.WORK_PASSION;
            case "chosen_superpower" -> UserField.CHOSEN_SUPERPOWER;
            case "time_travel_destination" -> UserField.TIME_TRAVEL_DESTINATION;
            case "dream_dinner_guest" -> UserField.DREAM_DINNER_GUEST;
            case "one_rule_as_ruler" -> UserField.ONE_RULE_AS_RULER;
            default -> null;
        };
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

            if (record.getUser() != null) {

                String newContent = fields.get(result.fieldName());
                String newContentHash = sha256(newContent);

                if (newContentHash.equals(record.getContentHash())) {
                    continue;
                }
            }

            AiModerationVerdict moderationVerdict = AiModerationVerdict.fromCode(result.aiVerdict());

            FinalModerationStatus finalStatus = getFinalStatus(result);
            record
                    .setUser(getUser(userId))
                    .setFieldName(UserField.fromSnakeName(result.fieldName()))
                    .setContentHash(sha256(content))
                    .setAiVerdict(moderationVerdict)
                    .setAiScore(BigDecimal.valueOf(result.aiScore()))
                    .setAiCheckedAt(Instant.now())
                    .setAppealStatus(null)
                    .setHumanVerdict(null)
                    .setHumanCheckedAt(null)
                    .setHumanModerator(null)
                    .setFinalStatus(finalStatus);

            records.add(record);
        }

        moderationRepository.saveAll(records);
        eventPublisher.publishEvent(new PendingTextsCountChangedEvent());

        return response.results().stream()
                .collect(Collectors.toMap(ModerationResult::fieldName, r -> r));
    }

    @Override
    public ServerResponse<Integer> getCntItemsToModerate() {

        int cntToModerate = moderationRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        return new ServerResponse<Integer>().setPayload(cntToModerate).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public ServerResponse<PendingTextDto> getTextToModerate(User currentUser) {

        Optional<Moderation> optNext = moderationRepository.findNextForModeration();

        if (optNext.isEmpty()) {
            return new ServerResponse<PendingTextDto>().setPayload(null).setStatus(Status.SUCCESS);
        }

        Moderation moderation = optNext.get();
        moderation
                .setLockedBy(currentUser)
                .setLockedAt(Instant.now());

        Moderation withUser = moderationRepository.findByIdWithUser(moderation.getId())
                .orElseThrow(ModerationNotFoundException::new);
        User user = withUser.getUser();

        PendingTextDto dto = new PendingTextDto()
                .setModerationId(moderation.getId())
                .setGender(user.getGender().getId())
                .setContentHash(withUser.getContentHash())
                .setUserName(user.getName())
                .setUserAge((int) ChronoUnit.YEARS.between(user.getBirthDate(), LocalDate.now()))
                .setContent(findContentField(moderation, user))
                .setFieldName(moderation.getFieldName().getDescription());

        eventPublisher.publishEvent(new PendingTextsCountChangedEvent());

        return new ServerResponse<PendingTextDto>().setPayload(dto).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void approveText(PendingTextDto text) {

        Moderation moderation = moderationRepository.findByIdWithUser(text.getModerationId())
                .orElseThrow(ModerationNotFoundException::new);

        checkHash(text, moderation);
        AppealStatus appealStatus = moderation.getAppealStatus() != null ? AppealStatus.RESOLVED : null;

        moderation
                .setAppealStatus(appealStatus)
                .setFinalStatus(FinalModerationStatus.APPROVED)
                .setHumanCheckedAt(Instant.now())
                .setHumanVerdict(HumanModerationVerdict.APPROVED)
                .setLockedAt(null)
                .setLockedBy(null)
                .setUpdatedAt(Instant.now());

        String key = FIELDS_MODERATION_STATS + moderation.getUser().getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(key);

        eventPublisher.publishEvent(new TextModeratedEvent().setModeration(moderation));
    }

    private void checkHash(PendingTextDto text, Moderation moderation) {

        if (!text.getContentHash().equals(moderation.getContentHash())) {

            throw new TextChangedException();
        }
    }

    private String findContentField(Moderation moderation, User user) {

        AutoPortrait portrait = user.getAutoPortrait();

        return switch (moderation.getFieldName()) {
            case UserField.ABOUT_ME -> user.getAboutMe();
            case UserField.ABOUT_PARTNER -> user.getAboutPartner();
            case UserField.HOBBIES -> portrait.getHobbies();
            case UserField.WEEKEND_IDEAL -> portrait.getWeekendIdeal();
            case UserField.CULTURAL_TASTE -> portrait.getCulturalTaste();
            case UserField.CURRENT_DREAM -> portrait.getCurrentDream();
            case UserField.WORK_PASSION -> portrait.getWorkPassion();
            case UserField.CHOSEN_SUPERPOWER -> portrait.getChosenSuperpower();
            case UserField.TIME_TRAVEL_DESTINATION -> portrait.getTimeTravelDestination();
            case UserField.DREAM_DINNER_GUEST -> portrait.getDreamDinnerGuest();
            default -> portrait.getOneRuleAsRuler();
        };
    }

    private void saveModerationRecord(ModerationResult result, String content) {

        UserField field = UserField.fromSnakeName(result.fieldName());
        Moderation record = moderationRepository
                .findByUserIdAndFieldName(result.userId(), field)
                .orElseGet(Moderation::new);

        // Если запись уже была
        if (record.getUser() != null) {

            String newContentHash = sha256(content);

            // Если content не изменился, просто возвращаем управление
            if (newContentHash.equals(record.getContentHash())) {

                return;
            }
        }

        FinalModerationStatus finalStatus = getFinalStatus(result);

        record
                .setUser(getUser(result.userId()))
                .setFieldName(UserField.fromSnakeName(result.fieldName()))
                .setContentHash(sha256(content))
                .setAiVerdict(AiModerationVerdict.fromCode(result.aiVerdict()))
                .setAiScore(BigDecimal.valueOf(result.aiScore()))
                .setAiCheckedAt(Instant.now())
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