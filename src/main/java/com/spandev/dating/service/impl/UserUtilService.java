package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import com.spandev.dating.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;

import static com.spandev.dating.constant.Constants.MAX_AGE;
import static com.spandev.dating.constant.Constants.MIN_AGE;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserUtilService {

    private final UserMapper mapper;

    public User buildUser(UserRegDto dto) {

        log.info("Хочу создать объект User. Email: {}", dto.getEmail());

        User user = mapper.dtoToUser(dto);

        user
                .setUuidId(dto.getUuidId())
                .setAttachmentType(AttachmentType.NA)
                .setConflictStyle(ConflictStyle.NA)
                .setCommunicationFormat(CommunicationFormat.NA)
                .setTravelStyle(TravelStyle.NA)
                .setHumorStyle(HumorStyle.NA)
                .setSocialEnergy(SocialEnergy.NA)
                .setPlanningStyle(PlanningStyle.NA)
                .setLifePace(LifePace.NA)
                .setPartnerAgeFrom(MIN_AGE)
                .setPartnerAgeTo(MAX_AGE)
                .setPremium(Instant.now())
                .setAccessType(AccessType.APP_USER)
                .setIncognito(false)
                .setVerified(false)
                .setHideFromUnregistered(false)
                .setRespectMyAgeRange(false)
                .setNotifyMessages(false)
                .setNotifyGuests(false)
                .setNotifyLikes(false)
                .setNotifyGifts(true)
                .setAvatar("default")
                .setBalance(0)
                .setReadinessStatuses(Collections.singletonList(ReadinessStatuses.fromId(9999)))
                .setAlcohol(Alcohol.fromId(9999))
                .setChildren(Children.fromId(9999))
                .setInterests(Collections.singletonList(Interests.fromId(9999)))
                .setLanguages(Collections.singletonList(Languages.fromId(9999)))
                .setPets(Pets.fromId(9999))
                .setProfessions(Collections.singletonList(Professions.fromId(9999)))
                .setSmoking(Smoking.fromId(9999))
                .setCreatedAt(Instant.now())
                .setProfileVersion(1)
                .setPhotoAccessVersion(1);

        log.info("УСПЕШНО! Пользователя создал");

        return user;
    }

    @Transactional(readOnly = true)
    private boolean mailDoesNotExist(String mail) {

        return true;
    }
}
