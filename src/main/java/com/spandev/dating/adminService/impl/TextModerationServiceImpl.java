package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.TextModerationService;
import com.spandev.dating.adminService.util.AdminServiceUtil;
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
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.feign.ModerationClient;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.APPROVE;
import static com.spandev.dating.constant.Constants.REJECT;
import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;

@Slf4j
@Service
@RequiredArgsConstructor
public class TextModerationServiceImpl implements TextModerationService {

    private final ModerationClient client;

    private final ModerationRepository moderationRepository;

    private final UserRepository userRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final UserCacheService userCacheService;

    private final AdminServiceUtil adminServiceUtil;

    private final HmacUtil hmacUtil;

    /**
     * Модерирует одно поле. Возвращает ModerationResult.
     */
    @Override
    @Transactional
    public ModerationResult moderate(Long userId, String fieldName, String content) {

        if (content.isBlank()) {
            handleEmptyContent(userId, fieldName);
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

    private void handleEmptyContent(Long userId, String fieldName) {

        UserField field = mapUserField(fieldName);
        moderationRepository.deleteByUserIdAndFieldName(userId, field);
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
                String newContentHash = hmacUtil.sha256(newContent);

                if (newContentHash.equals(record.getContentHash())) {
                    continue;
                }
            }

            AiModerationVerdict moderationVerdict = AiModerationVerdict.fromCode(result.aiVerdict());

            FinalModerationStatus finalStatus = adminServiceUtil.getFinalStatus(moderationVerdict);
            record
                    .setUser(getUser(userId))
                    .setFieldName(UserField.fromSnakeName(result.fieldName()))
                    .setContentHash(hmacUtil.sha256(content))
                    .setAiVerdict(moderationVerdict)
                    .setAiScore(BigDecimal.valueOf(result.aiScore()))
                    .setAiCheckedAt(Instant.now())
                    .setLockedAt(null)
                    .setLockedBy(null)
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

    /**
     * Возвращает текст из очереди на модерацию
     */
    @Override
    @Transactional
    public ServerResponse<PendingItemDto> getTextToModerate(User currentUser) {

        Optional<Moderation> optNext = moderationRepository.findNextForModeration();

        if (optNext.isEmpty()) {

            // Текстов для модерации нет
            return new ServerResponse<PendingItemDto>().setPayload(null).setStatus(Status.SUCCESS);
        }

        Instant lockedAt = Instant.now();
        Moderation moderation = optNext.get();
        moderation
                .setLockedBy(currentUser)
                .setLockedAt(lockedAt);

        Moderation withUser = moderationRepository.findByIdWithUser(moderation.getId())
                .orElseThrow(ModerationNotFoundException::new);
        User user = withUser.getUser();

        PendingItemDto dto = new PendingItemDto()
                .setModerationId(moderation.getId())
                .setGender(user.getGender().getId())
                .setContentHash(withUser.getContentHash())
                .setUserName(user.getName())
                .setUserAge((int) ChronoUnit.YEARS.between(user.getBirthDate(), LocalDate.now()))
                .setContent(findContentField(moderation, user))
                .setLockedAt(lockedAt.getEpochSecond())
                .setFieldName(moderation.getFieldName().getDescription());

        eventPublisher.publishEvent(new PendingTextsCountChangedEvent());

        return new ServerResponse<PendingItemDto>().setPayload(dto).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void handleModerateText(User currentUser, PendingItemDto text, String decision) {

        Optional<Moderation> optModeration = moderationRepository.findByIdWithUser(text.getModerationId());

        if (optModeration.isEmpty() || textChanged(text, optModeration.get())) {

            return;
        }

        Moderation moderation = optModeration.get();
        FinalModerationStatus finalStatus = null;
        HumanModerationVerdict verdict = null;

        if (APPROVE.equals(decision)) {

            finalStatus = FinalModerationStatus.APPROVED;
            verdict = HumanModerationVerdict.APPROVED;
        } else if (REJECT.equals(decision)) {

            finalStatus = FinalModerationStatus.REJECTED;
            verdict = HumanModerationVerdict.REJECTED;
        }

        AppealStatus appealStatus = moderation.getAppealStatus() != null ? AppealStatus.RESOLVED : null;

        moderation
                .setAppealStatus(appealStatus)
                .setFinalStatus(finalStatus)
                .setHumanCheckedAt(Instant.now())
                .setHumanVerdict(verdict)
                .setHumanModerator(currentUser)
                .setLockedAt(null)
                .setLockedBy(null)
                .setUpdatedAt(Instant.now());

        String key = FIELDS_MODERATION_STATS + moderation.getUser().getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(key);

        eventPublisher.publishEvent(new TextModeratedEvent().setModeration(moderation));
    }

    @Override
    @Transactional
    public void revokeLastDecision(PendingItemDto text) {

        Optional<Moderation> optModeration = moderationRepository.findByIdWithUser(text.getModerationId());

        if (optModeration.isEmpty() || textChanged(text, optModeration.get())) {

            return;
        }

        Moderation moderation = optModeration.get();
        AppealStatus appealStatus = moderation.getAppealStatus() != null ? AppealStatus.PENDING : null;

        moderation
                .setAppealStatus(appealStatus)
                .setFinalStatus(FinalModerationStatus.PENDING)
                .setHumanModerator(null)
                .setHumanCheckedAt(null)
                .setHumanVerdict(null)
                .setLockedAt(null)
                .setLockedBy(null)
                .setUpdatedAt(Instant.now());

        String key = FIELDS_MODERATION_STATS + moderation.getUser().getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(key);

        eventPublisher.publishEvent(new TextModeratedEvent().setModeration(moderation));
        eventPublisher.publishEvent(new PendingTextsCountChangedEvent());
    }

    private boolean textChanged(PendingItemDto text, Moderation moderation) {

        return !text.getContentHash().equals(moderation.getContentHash());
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

        String newContentHash = hmacUtil.sha256(content);

        // Если запись уже была
        if (record.getUser() != null) {

            // Если content не изменился, просто возвращаем управление
            if (newContentHash.equals(record.getContentHash())) {

                return;
            }
        }

        AiModerationVerdict verdict = AiModerationVerdict.fromCode(result.aiVerdict());
        FinalModerationStatus finalStatus = adminServiceUtil.getFinalStatus(verdict);

        record
                .setUser(getUser(result.userId()))
                .setFieldName(UserField.fromSnakeName(result.fieldName()))
                .setContentHash(newContentHash)
                .setAiVerdict(AiModerationVerdict.fromCode(result.aiVerdict()))
                .setAiScore(BigDecimal.valueOf(result.aiScore()))
                .setAiCheckedAt(Instant.now())
                .setLockedBy(null)
                .setLockedAt(null)
                .setHumanVerdict(null)
                .setHumanCheckedAt(null)
                .setHumanModerator(null)
                .setAppealStatus(null)
                .setFinalStatus(finalStatus);

        moderationRepository.save(record);
    }

    private User getUser(Long userId) {

        return userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    }
}