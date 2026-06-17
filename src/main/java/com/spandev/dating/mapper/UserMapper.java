package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.gift.ProfileGiftDto;
import com.spandev.dating.dto.user.UserInteractionDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.Gift;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import com.spandev.dating.exception.CityNotFoundException;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.CityService;
import com.spandev.dating.service.util.DataEncryptionService;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Mapper(config = CentralMapperConfig.class)
public abstract class UserMapper {

    private CityService cityService;

    protected UserRepository userRepository;

    protected DataEncryptionService emailCrypto;

    @Autowired
    public void setCityService(CityService cityService) {

        this.cityService = cityService;
    }

    @Autowired
    public void setUserRepository(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Autowired
    public void setEmailCrypto(DataEncryptionService emailCrypto) {

        this.emailCrypto = emailCrypto;
    }

    @Mapping(target = "mainCity", source = "user", qualifiedByName = "mapToMainCity")
    @Mapping(target = "secondaryCities", source = "user", qualifiedByName = "mapToSecondaryCities")
    @Mapping(target = "uuid", source = "user", qualifiedByName = "mapToUuid")
    @Mapping(target = "autoPortrait", ignore = true)
    @Mapping(target = "gifts", source = "user", qualifiedByName = "mapToGifts")
    @Mapping(target = "premium", source = "user", qualifiedByName = "mapToPremium")
    @Mapping(target = "avatar", source = "user.avatar")
    @Mapping(target = "age", source = "user.birthDate", qualifiedByName = "mapToAge")
    @Mapping(target = "goal", source = "user", qualifiedByName = "mapToIntGoal")
    @Mapping(target = "attachmentType", source = "user", qualifiedByName = "mapToIntAttachmentType")
    @Mapping(target = "conflictStyle", source = "user", qualifiedByName = "mapToIntConflictStyle")
    @Mapping(target = "communicationFormat", source = "user", qualifiedByName = "mapToIntCommunicationFormat")
    @Mapping(target = "travelStyle", source = "user", qualifiedByName = "mapToIntTravelStyle")
    @Mapping(target = "humorStyle", source = "user", qualifiedByName = "mapToIntHumorStyle")
    @Mapping(target = "socialEnergy", source = "user", qualifiedByName = "mapToIntSocialEnergy")
    @Mapping(target = "planningStyle", source = "user", qualifiedByName = "mapToIntPlanningStyle")
    @Mapping(target = "lifePace", source = "user", qualifiedByName = "mapToIntLifePace")
    @Mapping(target = "gender", source = "gender", qualifiedByName = "mapToIntGender")
    @Mapping(target = "readinessStatuses", source = "user", qualifiedByName = "mapToIntReadinessStatusesList")
    @Mapping(target = "alcohol", source = "user", qualifiedByName = "mapToAlcohol")
    @Mapping(target = "children", source = "user", qualifiedByName = "mapToChildren")
    @Mapping(target = "interests", source = "user", qualifiedByName = "mapToInterests")
    @Mapping(target = "languages", source = "user", qualifiedByName = "mapToLanguages")
    @Mapping(target = "pets", source = "user", qualifiedByName = "mapToPets")
    @Mapping(target = "professions", source = "user", qualifiedByName = "mapToProfessions")
    @Mapping(target = "smoking", source = "user", qualifiedByName = "mapToSmoking")
    @Mapping(target = "email", source = "user", qualifiedByName = "mapToEmail")
    public abstract UserProfileDto buildUserProfileDto(User user, @Context String currentUserEmailHash);

    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "strToLocalDate")
    @Mapping(target = "mainCity", source = "cityId", qualifiedByName = "idToCity")
    @Mapping(target = "goal", source = "goal", qualifiedByName = "mapToGoal")
    @Mapping(target = "gender", source = "gender", qualifiedByName = "mapToGender")
    @Mapping(target = "emailIv", ignore = true)
    @Mapping(target = "emailEncrypted", ignore = true)
    @Mapping(target = "emailHash", ignore = true)
    public abstract User dtoToUser(UserRegDto dto);

    @Mapping(target = "actionTime", ignore = true)
    @Mapping(target = "urls", ignore = true)
    @Mapping(target = "onlineStatus", ignore = true)
    @Mapping(target = "premium", source = "user", qualifiedByName = "mapToPremium")
    @Mapping(target = "age", source = "user.birthDate", qualifiedByName = "mapToAge")
    @Mapping(target = "picsCnt", ignore = true)
    @Mapping(target = "mainCity", source = "user", qualifiedByName = "toMainCityName")
    @Mapping(target = "secondaryCities", source = "user", qualifiedByName = "toSecondaryCitiesName")
    public abstract UserInteractionDto toUserInteractionDto(User user);

    @Named("mapToEmail")
    String mapToEmail(User user) {

        return emailCrypto.decrypt(user.getEmailEncrypted(), user.getEmailIv());
    }

    @Named("mapToUuid")
    UUID mapToUuid(User user) {

        return user.getUuidId();
    }

    @Named("toMainCityName")
    String toMainCityName(User user) {

        String cityName = cityService.findCityNameById(user.getMainCity().getId());
        if (cityName == null) {
            throw new CityNotFoundException();
        }

        return cityName;
    }

    @Named("toSecondaryCitiesName")
    List<String> toSecondaryCitiesName(User user) {

        List<Long> cityIds = user.getSecondaryCities().stream().map(City::getId).toList();
        return cityService.findCityNamesByIdsIn(cityIds);
    }

    @Named("mapToMainCity")
    CityDto mapToMainCity(User user) {

        City city = cityService.findCityById(user.getMainCity().getId());

        return new CityDto().setId(city.getId()).setName(city.getName()).setAreaName(city.getArea().getName());
    }

    @Named("mapToSecondaryCities")
    List<CityDto> mapToSecondaryCities(User user) {

        List<Long> cityIds = user.getSecondaryCities().stream().map(City::getId).toList();
        List<City> secondaryCitiesList = cityService.findCitiesByIdsIn(cityIds);

        return secondaryCitiesList.stream().map(city ->
                new CityDto()
                        .setId(city.getId())
                        .setName(city.getName())
                        .setAreaName(city.getArea().getName())
        ).toList();
    }

    @Named("mapToSmoking")
    Integer mapToSmoking(User user) {

        if (user.getSmoking() == null) return null;
        return user.getSmoking().getId();
    }

    @Named("mapToProfessions")
    List<Integer> mapToProfessions(User user) {

        if (user.getProfessions() == null || user.getProfessions().isEmpty()) return null;
        return user.getProfessions().stream().map(Professions::getId).toList();
    }

    @Named("mapToPets")
    Integer mapToPets(User user) {

        if (user.getPets() == null) return null;
        return user.getPets().getId();
    }

    @Named("mapToLanguages")
    List<Integer> mapToLanguages(User user) {

        if (user.getLanguages() == null || user.getLanguages().isEmpty()) return null;
        return user.getLanguages().stream().map(Languages::getId).toList();
    }

    @Named("mapToInterests")
    List<Integer> mapToInterests(User user) {

        if (user.getInterests() == null || user.getInterests().isEmpty()) return null;
        return user.getInterests().stream().map(Interests::getId).toList();
    }

    @Named("mapToChildren")
    Integer mapToChildren(User user) {

        if (user.getChildren() == null) return null;
        return user.getChildren().getId();
    }

    @Named("mapToAlcohol")
    Integer mapToAlcohol(User user) {

        if (user.getAlcohol() == null) return null;
        return user.getAlcohol().getId();
    }

    @Named("mapToPremium")
    boolean mapToPremium(User user) {

        return user.getPremium() != null && user.getPremium().isAfter(Instant.now());
    }

    @Named("mapToGifts")
    List<ProfileGiftDto> mapToGifts(User user, @Context String currentUserEmailHash) {

        if (user.getGifts() == null) {
            return new ArrayList<>();
        }

        List<ProfileGiftDto> giftsList = new ArrayList<>();

        Long id = -1L;
        // currentUserEmailHash == null если пользователь не аутентифицирован
        if (currentUserEmailHash != null) {

            User currentUser = userRepository.findByEmailHash(currentUserEmailHash).orElse(new User().setId(-1L));
            id = currentUser.getId();
        }

        for (Gift gift : user.getGifts()) {
            User fromUser = gift.getFromUser();
            boolean privateGift = gift.isPrivateGift();
            boolean anonymGift = gift.isAnonym();
            boolean anonymToAll = gift.isAnonymToAll();
            boolean msgSeen = gift.isMsgSeen();

            // Если подарок приватный и текущий пользователь не является владельцем профиля
            if (privateGift && !Objects.equals(id, user.getId())) {
                continue;
            }

            ProfileGiftDto dto = new ProfileGiftDto()
                    .setPrivateGift(privateGift)
                    .setAnonym(anonymGift)
                    .setMsgSeen(msgSeen)
                    .setAnonymToAll(anonymToAll);

            // Если пользователь на своей странице
            if (Objects.equals(id, user.getId())) {
                dto.setFromUser(anonymGift ? -1L : fromUser.getId())
                        .setUserAvatarDir(anonymGift ? "anonym" : fromUser.getAvatar())
                        .setUserName(anonymGift ? "anonym" : fromUser.getName())
                        .setUserAge(anonymGift ? -1 : mapAge(fromUser))
                        .setMessage(gift.getMessage())
                        .setGiftId(gift.getGiftId())
                        .setGiftedAt(gift.getGiftedAt().toString());
            } else {
                dto.setFromUser(anonymGift || anonymToAll ? -1L : fromUser.getId())
                        .setUserAvatarDir(anonymGift || anonymToAll ? "anonym" : fromUser.getAvatar())
                        .setUserName(anonymGift || anonymToAll ? "anonym" : fromUser.getName())
                        .setUserAge(anonymGift || anonymToAll ? -1 : mapAge(fromUser))
                        .setMessage(msgSeen ? gift.getMessage() : null)
                        .setGiftId(gift.getGiftId())
                        .setGiftedAt(gift.getGiftedAt().toString());
            }

            giftsList.add(dto);
        }

        return giftsList;
    }

    @Named("idToCity")
    City idToCity(Long id) {

        if (id == null) return null;
        return cityService.findCityById(id);
    }

    @Named("mapAge")
    int mapAge(User user) {

        if (user.getBirthDate() == null) {
            return 0;
        }
        return Period.between(user.getBirthDate(), LocalDate.now(ZoneId.of("UTC"))).getYears();
    }

    @Named("strToLocalDate")
    LocalDate strToLocalDate(String date) {

        if (date == null || date.isBlank()) {
            return null;
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return LocalDate.parse(date, fmt);
    }

    @Named("mapToGoal")
    Goal mapToGoal(int goal) {

        return Goal.fromId(goal);
    }

    @Named("mapToGender")
    Gender mapToGender(int gender) {

        return Gender.fromId(gender);
    }

    @Named("mapToIntGender")
    int mapToIntGender(Gender gender) {

        return gender.getId();
    }

    @Named("mapToIntReadinessStatusesList")
    List<Integer> mapToIntReadinessStatusesList(User user) {

        return user.getReadinessStatuses().stream().map(ReadinessStatuses::getId).toList();
    }

    @Named("mapToIntGoal")
    int mapToIntGoal(User user) {

        return user.getGoal().getId();
    }

    @Named("mapToIntAttachmentType")
    int mapToIntAttachmentType(User user) {

        return user.getAttachmentType().getId();
    }

    @Named("mapToIntConflictStyle")
    int mapToIntConflictStyle(User user) {

        return user.getConflictStyle().getId();
    }

    @Named("mapToIntCommunicationFormat")
    int mapToIntCommunicationFormat(User user) {

        return user.getCommunicationFormat().getId();
    }

    @Named("mapToIntTravelStyle")
    int mapToIntTravelStyle(User user) {

        return user.getTravelStyle().getId();
    }

    @Named("mapToIntHumorStyle")
    int mapToIntHumorStyle(User user) {

        return user.getHumorStyle().getId();
    }

    @Named("mapToIntSocialEnergy")
    int mapToIntSocialEnergy(User user) {

        return user.getSocialEnergy().getId();
    }

    @Named("mapToIntPlanningStyle")
    int mapToIntPlanningStyle(User user) {

        return user.getPlanningStyle().getId();
    }

    @Named("mapToIntLifePace")
    int mapToIntLifePace(User user) {

        return user.getLifePace().getId();
    }

    @Named("mapToAge")
    int mapToAge(LocalDate birthDate) {

        return Period.between(birthDate, LocalDate.now(ZoneId.of("UTC"))).getYears();
    }

}