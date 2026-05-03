package com.spandev.dating.service.impl;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.service.iface.ModerationService;
import com.spandev.dating.service.iface.PortraitService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortraitServiceImpl implements PortraitService {

    private final PortraitMapper portraitMapper;

    private final AutoPortraitRepository portraitRepository;

    private final UserCacheService userCacheService;

    private final ModerationService moderationService;

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    @Transactional
    public ServerResponse<PortraitDto> updPortrait(UUID userUuid, PortraitDto portraitDto, User currentUser) {

        if (!currentUser.getUuidId().equals(userUuid)) {
            log.error("ОШИБКА! Попытка обновить чужой портрет. UUID текущего пользователя: {}, UUID обновляемого пользователя: {}",
                    currentUser.getUuidId(), userUuid);
            return new ServerResponse<>(null, Status.CONFLICT);
        }

        PortraitDto updatedDto = new PortraitDto();
        sanitizeFields(portraitDto);
        AutoPortrait portrait = currentUser.getAutoPortrait();

        if (dtoNotEmpty(portraitDto)) {

            if (portrait == null) {

                portrait = createUserPortrait(currentUser, portraitDto);
            } else {

                portrait = updatePortrait(portrait, currentUser, portraitDto);
            }

            moderatePortrait(portraitDto, currentUser);

            portrait = portraitRepository.save(portrait);
            updatedDto = portraitMapper.toDto(portrait);
            currentUser.setAutoPortrait(portrait);
        } else {

            if (portrait != null) {
                portraitRepository.delete(portrait);
                currentUser.setAutoPortrait(null);
            }
        }

        String cacheKey = FIELDS_MODERATION_STATS + currentUser.getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        userCacheService.evictProfileCache(currentUser.getUuidId());
        log.debug("УСПЕШНО! Портрет обновил");

        return new ServerResponse<>(updatedDto, Status.PORTRAIT_UPDATED);
    }

    private void sanitizeFields(PortraitDto dto) {

        if (dto == null) return;
        dto.setHobbies(trimAndLimit(dto.getHobbies()));
        dto.setWeekendIdeal(trimAndLimit(dto.getWeekendIdeal()));
        dto.setCulturalTaste(trimAndLimit(dto.getCulturalTaste()));
        dto.setCurrentDream(trimAndLimit(dto.getCurrentDream()));
        dto.setWorkPassion(trimAndLimit(dto.getWorkPassion()));
        dto.setChosenSuperpower(trimAndLimit(dto.getChosenSuperpower()));
        dto.setTimeTravelDestination(trimAndLimit(dto.getTimeTravelDestination()));
        dto.setDreamDinnerGuest(trimAndLimit(dto.getDreamDinnerGuest()));
        dto.setOneRuleAsRuler(trimAndLimit(dto.getOneRuleAsRuler()));
    }

    private boolean dtoNotEmpty(PortraitDto dto) {

        return dto != null && (
                isNotEmpty(dto.getHobbies()) ||
                        isNotEmpty(dto.getWeekendIdeal()) ||
                        isNotEmpty(dto.getCulturalTaste()) ||
                        isNotEmpty(dto.getCurrentDream()) ||
                        isNotEmpty(dto.getWorkPassion()) ||
                        isNotEmpty(dto.getChosenSuperpower()) ||
                        isNotEmpty(dto.getTimeTravelDestination()) ||
                        isNotEmpty(dto.getDreamDinnerGuest()) ||
                        isNotEmpty(dto.getOneRuleAsRuler())
        );
    }

    private boolean isNotEmpty(String value) {

        return value != null && !value.trim().isEmpty();
    }

    private String trimAndLimit(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String trimmed = value.trim();

        if (trimmed.length() > 500) {
            log.debug("Обрезана строка с {} до 500 символов", trimmed.length());
            return trimmed.substring(0, 500);
        }

        return trimmed;
    }

    private AutoPortrait createUserPortrait(User currentUser, PortraitDto portraitDto) {

        log.info("Создаю портрет для пользователя с UUID {}", currentUser.getUuidId());
        AutoPortrait portrait = portraitMapper.toEntity(portraitDto);
        portrait.setUser(currentUser);

        return portrait;
    }

    private AutoPortrait updatePortrait(AutoPortrait portrait, User currentUser, PortraitDto portraitDto) {

        log.info("Обновляю портрет для пользователя с UUID {}", currentUser.getUuidId());
        return portraitMapper.updateFromDto(portraitDto, portrait);
    }

    private void moderatePortrait(PortraitDto portraitDto, User currentUser) {

        Map<String, String> portraitFields = getPortraitFields(portraitDto);
        moderationService.moderateBatch(currentUser.getId(), portraitFields);
    }

    private Map<String, String> getPortraitFields(PortraitDto portraitDto) {

        Map<String, String> result = new HashMap<>();

        for (Field f : portraitDto.getClass().getDeclaredFields()) {
            if (f.getName().equals("userId")) continue;

            f.setAccessible(true);
            try {
                Object value = f.get(portraitDto);
                if (value != null && !value.toString().isEmpty()) {
                    result.put(toSnakeCase(f.getName()), value.toString());
                }
            } catch (IllegalAccessException ignored) {
            }
        }

        return result;
    }

    private String toSnakeCase(String camelCase) {

        return camelCase.replaceAll("([A-Z])", "_$1").toLowerCase();
    }

}
