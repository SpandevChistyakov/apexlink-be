package com.spandev.dating.service.impl;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.service.iface.PortraitService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortraitServiceImpl implements PortraitService {

    private final PortraitMapper portraitMapper;

    private final AutoPortraitRepository portraitRepository;

    private final UserCacheService userCacheService;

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

            portrait = portraitRepository.save(portrait);
            updatedDto = portraitMapper.toDto(portrait);
            currentUser.setAutoPortrait(portrait);
        } else {

            if (portrait != null) {
                portraitRepository.delete(portrait);
                currentUser.setAutoPortrait(null);
            }
        }

        userCacheService.evictProfileCache(currentUser.getUuidId());
        log.debug("УСПЕШНО! Портрет обновил");

        return new ServerResponse<>(updatedDto, Status.PORTRAIT_UPDATED);
    }

    private void sanitizeFields(PortraitDto dto) {

        if (dto == null) return;

        dto.setBackground(trimAndLimit(dto.getBackground()));
        dto.setWorldView(trimAndLimit(dto.getWorldView()));
        dto.setLifeMotto(trimAndLimit(dto.getLifeMotto()));
        dto.setFormativeEvent(trimAndLimit(dto.getFormativeEvent()));
        dto.setSuccessDefinition(trimAndLimit(dto.getSuccessDefinition()));
        dto.setStrengths(trimAndLimit(dto.getStrengths()));
        dto.setGrowthAreas(trimAndLimit(dto.getGrowthAreas()));
        dto.setValuedQualitiesInOthers(trimAndLimit(dto.getValuedQualitiesInOthers()));
        dto.setForgivenessBoundaries(trimAndLimit(dto.getForgivenessBoundaries()));
        dto.setConflictStyle(trimAndLimit(dto.getConflictStyle()));
        dto.setCommunicationFormats(trimAndLimit(dto.getCommunicationFormats()));
        dto.setWorkPassion(trimAndLimit(dto.getWorkPassion()));
        dto.setHobbies(trimAndLimit(dto.getHobbies()));
        dto.setEnergySources(trimAndLimit(dto.getEnergySources()));
        dto.setEnergyDrains(trimAndLimit(dto.getEnergyDrains()));
        dto.setMorningRitual(trimAndLimit(dto.getMorningRitual()));
        dto.setWeekendIdeal(trimAndLimit(dto.getWeekendIdeal()));
        dto.setDigitalLife(trimAndLimit(dto.getDigitalLife()));
        dto.setCulturalTaste(trimAndLimit(dto.getCulturalTaste()));
        dto.setFoodPreferences(trimAndLimit(dto.getFoodPreferences()));
        dto.setTravelStyle(trimAndLimit(dto.getTravelStyle()));
        dto.setSpecialPlaces(trimAndLimit(dto.getSpecialPlaces()));
        dto.setSensoryPreferences(trimAndLimit(dto.getSensoryPreferences()));
        dto.setFavoriteFlowers(trimAndLimit(dto.getFavoriteFlowers()));
        dto.setProudestMoment(trimAndLimit(dto.getProudestMoment()));
        dto.setAdventurousAct(trimAndLimit(dto.getAdventurousAct()));
        dto.setChildhoodDream(trimAndLimit(dto.getChildhoodDream()));
        dto.setCurrentDream(trimAndLimit(dto.getCurrentDream()));
        dto.setHappinessDefinition(trimAndLimit(dto.getHappinessDefinition()));
        dto.setFears(trimAndLimit(dto.getFears()));
        dto.setChosenSuperpower(trimAndLimit(dto.getChosenSuperpower()));
        dto.setTimeTravelDestination(trimAndLimit(dto.getTimeTravelDestination()));
        dto.setDreamDinnerGuest(trimAndLimit(dto.getDreamDinnerGuest()));
        dto.setOneRuleAsRuler(trimAndLimit(dto.getOneRuleAsRuler()));
    }

    private boolean dtoNotEmpty(PortraitDto dto) {

        return dto != null && (
                isNotEmpty(dto.getBackground()) ||
                        isNotEmpty(dto.getWorldView()) ||
                        isNotEmpty(dto.getLifeMotto()) ||
                        isNotEmpty(dto.getFormativeEvent()) ||
                        isNotEmpty(dto.getSuccessDefinition()) ||
                        isNotEmpty(dto.getStrengths()) ||
                        isNotEmpty(dto.getGrowthAreas()) ||
                        isNotEmpty(dto.getValuedQualitiesInOthers()) ||
                        isNotEmpty(dto.getForgivenessBoundaries()) ||
                        isNotEmpty(dto.getConflictStyle()) ||
                        isNotEmpty(dto.getCommunicationFormats()) ||
                        isNotEmpty(dto.getWorkPassion()) ||
                        isNotEmpty(dto.getHobbies()) ||
                        isNotEmpty(dto.getEnergySources()) ||
                        isNotEmpty(dto.getEnergyDrains()) ||
                        isNotEmpty(dto.getMorningRitual()) ||
                        isNotEmpty(dto.getWeekendIdeal()) ||
                        isNotEmpty(dto.getDigitalLife()) ||
                        isNotEmpty(dto.getCulturalTaste()) ||
                        isNotEmpty(dto.getFoodPreferences()) ||
                        isNotEmpty(dto.getTravelStyle()) ||
                        isNotEmpty(dto.getSpecialPlaces()) ||
                        isNotEmpty(dto.getSensoryPreferences()) ||
                        isNotEmpty(dto.getFavoriteFlowers()) ||
                        isNotEmpty(dto.getProudestMoment()) ||
                        isNotEmpty(dto.getAdventurousAct()) ||
                        isNotEmpty(dto.getChildhoodDream()) ||
                        isNotEmpty(dto.getCurrentDream()) ||
                        isNotEmpty(dto.getHappinessDefinition()) ||
                        isNotEmpty(dto.getFears()) ||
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

}
