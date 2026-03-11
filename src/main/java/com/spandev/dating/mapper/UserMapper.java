package com.spandev.dating.mapper;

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
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.EmailCrypto;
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
import java.util.*;

import static com.spandev.dating.constant.Constants.SPRING;

@Mapper(componentModel = SPRING)
public abstract class UserMapper {

    protected CityRepository cityRepository;

    protected UserRepository userRepository;

    protected UserPhotoRepository photoRepository;

    protected EmailCrypto emailCrypto;

    @Autowired
    public void setCityRepository(CityRepository cityRepository) {

        this.cityRepository = cityRepository;
    }

    @Autowired
    public void setPhotoRepository(UserPhotoRepository photoRepository) {

        this.photoRepository = photoRepository;
    }

    @Autowired
    public void setUserRepository(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Autowired
    public void setEmailCrypto(EmailCrypto emailCrypto) {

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
    @Mapping(target = "goals", source = "user", qualifiedByName = "mapToIntGoalList")
    @Mapping(target = "readinessStatuses", source = "user", qualifiedByName = "mapToIntReadinessStatusesList")
    @Mapping(target = "alcohol", source = "user", qualifiedByName = "mapToAlcohol")
    @Mapping(target = "children", source = "user", qualifiedByName = "mapToChildren")
    @Mapping(target = "interests", source = "user", qualifiedByName = "mapToInterests")
    @Mapping(target = "languages", source = "user", qualifiedByName = "mapToLanguages")
    @Mapping(target = "pets", source = "user", qualifiedByName = "mapToPets")
    @Mapping(target = "professions", source = "user", qualifiedByName = "mapToProfessions")
    @Mapping(target = "relations", source = "user", qualifiedByName = "mapToRelations")
    @Mapping(target = "smoking", source = "user", qualifiedByName = "mapToSmoking")
    @Mapping(target = "email", source = "user", qualifiedByName = "mapToEmail")
    public abstract UserProfileDto buildUserProfileDto(User user, @Context String currentUserEmailHash);

    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "strToLocalDate")
    @Mapping(target = "mainCity", source = "cityId", qualifiedByName = "idToCity")
    @Mapping(target = "goals", source = "goal", qualifiedByName = "mapToGoalList")
    @Mapping(target = "emailIv", ignore = true)
    @Mapping(target = "emailEncrypted", ignore = true)
    @Mapping(target = "emailHash", ignore = true)
    public abstract User dtoToUser(UserRegDto dto);

    @Mapping(target = "viewedAt", ignore = true)
    @Mapping(target = "urls", ignore = true)
    @Mapping(target = "onlineStatus", ignore = true)
    @Mapping(target = "premium", source = "user", qualifiedByName = "mapToPremium")
    @Mapping(target = "age", source = "user.birthDate", qualifiedByName = "mapToAge")
    @Mapping(target = "picsCnt", source = "user", qualifiedByName = "toPicsCnt")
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

        String cityName = cityRepository.findCityNameById(user.getMainCity().getId());
        if (cityName == null) {
            throw new CityNotFoundException();
        }

        return cityName;
    }

    @Named("toSecondaryCitiesName")
    List<String> toSecondaryCitiesName(User user) {

        List<Long> cityIds = user.getSecondaryCities().stream().map(City::getId).toList();
        return cityRepository.findCityNamesByIdsIn(cityIds);
    }

    @Named("mapToMainCity")
    CityDto mapToMainCity(User user) {

        City city = cityRepository.findById(user.getMainCity().getId())
                .orElseThrow(() -> new CityNotFoundException("Не могу найти город с ID " + user.getMainCity().getId()));

        return new CityDto().setId(city.getId()).setName(city.getName()).setAreaName(city.getArea().getName());
    }

    @Named("mapToSecondaryCities")
    List<CityDto> mapToSecondaryCities(User user) {

        List<Long> cityIds = user.getSecondaryCities().stream().map(City::getId).toList();
        List<City> secondaryCitiesList = cityRepository.findByIdIn(cityIds);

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

    @Named("mapToRelations")
    Integer mapToRelations(User user) {

        if (user.getRelations() == null) return null;
        return user.getRelations().getId();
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
        User currentUser = userRepository.findByEmailHash(currentUserEmailHash).orElse(new User().setId(-1L));

        for (Gift gift : user.getGifts()) {
            User fromUser = gift.getFromUser();
            boolean privateGift = gift.isPrivateGift();
            boolean anonymGift = gift.isAnonym();
            boolean anonymToAll = gift.isAnonymToAll();
            boolean msgSeen = gift.isMsgSeen();

            // Если подарок приватный и текущий пользователь не является владельцем профиля
            if (privateGift && !Objects.equals(currentUser.getId(), user.getId())) {
                continue;
            }

            ProfileGiftDto dto = new ProfileGiftDto()
                    .setPrivateGift(privateGift)
                    .setAnonym(anonymGift)
                    .setMsgSeen(msgSeen)
                    .setAnonymToAll(anonymToAll);

            // Если пользователь на своей странице
            if (Objects.equals(currentUser.getId(), user.getId())) {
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
        return cityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Не могу найти город с ID " + id));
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

    @Named("mapToGoalList")
    List<Goal> mapToGoalList(int goal) {

        return Collections.singletonList(Goal.fromId(goal));
    }

    @Named("mapToIntReadinessStatusesList")
    List<Integer> mapToIntReadinessStatusesList(User user) {

        return user.getReadinessStatuses().stream().map(ReadinessStatuses::getId).toList();
    }

    @Named("mapToIntGoalList")
    List<Integer> mapToIntGoalList(User user) {

        return user.getGoals().stream().map(Goal::getId).toList();
    }

    @Named("mapToAge")
    int mapToAge(LocalDate birthDate) {

        return Period.between(birthDate, LocalDate.now(ZoneId.of("UTC"))).getYears();
    }

    @Named("toPicsCnt")
    int toPicsCnt(User user) {

        return photoRepository.getPhotoCountByUser(user.getId());
    }

}