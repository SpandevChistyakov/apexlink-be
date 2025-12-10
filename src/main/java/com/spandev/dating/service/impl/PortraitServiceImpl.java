package com.spandev.dating.service.impl;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.PortraitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortraitServiceImpl implements PortraitService {

    private final PortraitMapper portraitMapper;

    private final UserRepository userRepository;

    private final AutoPortraitRepository portraitRepository;

    @Override
    @Transactional
    public ServerResponse<PortraitDto> updPortrait(UUID userUuid, PortraitDto portraitDto, User currentUser) {

        if (!currentUser.getUuidId().equals(userUuid)) {
            log.error("ОШИБКА! Попытка обновить чужой портрет. UUID текущего пользователя: {}, UUID обновляемого пользователя: {}",
                    currentUser.getUuidId(), userUuid);
            return new ServerResponse<>(null, Status.CONFLICT);
        }

        sanitizeFields(portraitDto);

        AutoPortrait portrait = currentUser.getAutoPortrait();

        if (portrait == null) {

            log.info("Создаю портрет для пользователя с UUID {}", currentUser.getUuidId());
            portrait = portraitMapper.toEntity(portraitDto);
            portrait.setUser(currentUser);
        } else {

            log.info("Обновляю портрет для пользователя с UUID {}", currentUser.getUuidId());
            portrait = portraitMapper.updateFromDto(portraitDto, portrait);
        }

        portrait = portraitRepository.save(portrait);

        currentUser.setAutoPortrait(portrait);
        userRepository.save(currentUser);
        PortraitDto updatedDto = portraitMapper.toDto(portrait);

        log.debug("УСПЕШНО! Портрет обновил");

        return new ServerResponse<>(updatedDto, Status.PORTRAIT_UPDATED);
    }

    private void sanitizeFields(PortraitDto dto) {

        if (dto == null) return;

        dto.setEducation(trimAndLimit(dto.getEducation()));
        dto.setReligionImportance(trimAndLimit(dto.getReligionImportance()));
        dto.setLifeMotto(trimAndLimit(dto.getLifeMotto()));
        dto.setFormativeEvent(trimAndLimit(dto.getFormativeEvent()));
        dto.setSuccessDefinition(trimAndLimit(dto.getSuccessDefinition()));
        dto.setVirtues(trimAndLimit(dto.getVirtues()));
        dto.setFlaws(trimAndLimit(dto.getFlaws()));
        dto.setValuedQualitiesInOthers(trimAndLimit(dto.getValuedQualitiesInOthers()));
        dto.setForgivenessBoundaries(trimAndLimit(dto.getForgivenessBoundaries()));
        dto.setDealbreakersInPeople(trimAndLimit(dto.getDealbreakersInPeople()));
        dto.setConflictStyle(trimAndLimit(dto.getConflictStyle()));
        dto.setWorkPassion(trimAndLimit(dto.getWorkPassion()));
        dto.setHobbies(trimAndLimit(dto.getHobbies()));
        dto.setEnergySourcesDrains(trimAndLimit(dto.getEnergySourcesDrains()));
        dto.setMorningRitual(trimAndLimit(dto.getMorningRitual()));
        dto.setAttitudeToSwearing(trimAndLimit(dto.getAttitudeToSwearing()));
        dto.setOpinionOnTv(trimAndLimit(dto.getOpinionOnTv()));
        dto.setFavoriteMusic(trimAndLimit(dto.getFavoriteMusic()));
        dto.setFavoriteMovies(trimAndLimit(dto.getFavoriteMovies()));
        dto.setFavoriteBooks(trimAndLimit(dto.getFavoriteBooks()));
        dto.setFavoriteFood(trimAndLimit(dto.getFavoriteFood()));
        dto.setNostalgicFood(trimAndLimit(dto.getNostalgicFood()));
        dto.setFavoritePlaces(trimAndLimit(dto.getFavoritePlaces()));
        dto.setSpecialPlaces(trimAndLimit(dto.getSpecialPlaces()));
        dto.setFavoriteScent(trimAndLimit(dto.getFavoriteScent()));
        dto.setFavoriteFlowers(trimAndLimit(dto.getFavoriteFlowers()));
        dto.setMostAdventurousAct(trimAndLimit(dto.getMostAdventurousAct()));
        dto.setChildhoodDreamJob(trimAndLimit(dto.getChildhoodDreamJob()));
        dto.setHappinessDefinition(trimAndLimit(dto.getHappinessDefinition()));
        dto.setBestInLife(trimAndLimit(dto.getBestInLife()));
        dto.setWorstInLife(trimAndLimit(dto.getWorstInLife()));
        dto.setBiggestFear(trimAndLimit(dto.getBiggestFear()));
        dto.setChosenSuperpower(trimAndLimit(dto.getChosenSuperpower()));
        dto.setTimeTravelDestination(trimAndLimit(dto.getTimeTravelDestination()));
        dto.setDreamDinnerGuest(trimAndLimit(dto.getDreamDinnerGuest()));
        dto.setOneRuleAsRuler(trimAndLimit(dto.getOneRuleAsRuler()));
    }

    private String trimAndLimit(String value) {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        if (trimmed.length() > 500) {
            log.debug("Обрезана строка с {} до 500 символов", trimmed.length());
            return trimmed.substring(0, 500);
        }

        return trimmed;
    }

}
