package com.spandev.dating.mapper;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.gift.ProfileGiftDto;
//import com.spandev.dating.dto.user.UserEntityDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.Gift;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.*;
import com.spandev.dating.exception.CityNotFoundException;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Mapper(componentModel = "spring")
public abstract class UserMapper {

    protected CityRepository cityRepository;

    protected UserRepository userRepository;

    @Autowired
    public void setCityRepository(CityRepository cityRepository) {

        this.cityRepository = cityRepository;
    }

    @Autowired
    public void setUserRepository(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Mapping(target = "mainCity", source = "user", qualifiedByName = "mapToMainCity")
    @Mapping(target = "secondaryCities", source = "user", qualifiedByName = "mapToSecondaryCities")
    @Mapping(target = "uuid", source = "user", qualifiedByName = "mapToUuid")
    @Mapping(target = "userPhotos", source = "user", qualifiedByName = "mapToPhoto")
    @Mapping(target = "gifts", source = "user", qualifiedByName = "mapToGifts")
    @Mapping(target = "premium", source = "user", qualifiedByName = "mapToPremium")
    @Mapping(target = "vip", source = "user", qualifiedByName = "mapToVip")
    @Mapping(target = "autoPortrait", source = "portrait", qualifiedByName = "mapToAutoPortrait")
    @Mapping(target = "age", source = "user.birthDate", qualifiedByName = "mapToAge")
    @Mapping(target = "goals", source = "user", qualifiedByName = "mapToIntGoalList")
    @Mapping(target = "zodiac", source = "user", qualifiedByName = "mapToZodiac")
    @Mapping(target = "alcohol", source = "user", qualifiedByName = "mapToAlcohol")
    @Mapping(target = "auto", source = "user", qualifiedByName = "mapToAuto")
    @Mapping(target = "bodyFeatures", source = "user", qualifiedByName = "mapToBodyFeatures")
    @Mapping(target = "bodyType", source = "user", qualifiedByName = "mapToBodyType")
    @Mapping(target = "children", source = "user", qualifiedByName = "mapToChildren")
    @Mapping(target = "education", source = "user", qualifiedByName = "mapToEducation")
    @Mapping(target = "eyes", source = "user", qualifiedByName = "mapToEyes")
    @Mapping(target = "hair", source = "user", qualifiedByName = "mapToHair")
    @Mapping(target = "house", source = "user", qualifiedByName = "mapToHouse")
    @Mapping(target = "interests", source = "user", qualifiedByName = "mapToInterests")
    @Mapping(target = "languages", source = "user", qualifiedByName = "mapToLanguages")
    @Mapping(target = "pets", source = "user", qualifiedByName = "mapToPets")
    @Mapping(target = "professions", source = "user", qualifiedByName = "mapToProfessions")
    @Mapping(target = "relations", source = "user", qualifiedByName = "mapToRelations")
    @Mapping(target = "smoking", source = "user", qualifiedByName = "mapToSmoking")
    @Mapping(target = "sports", source = "user", qualifiedByName = "mapToSports")
    @Mapping(target = "wealth", source = "user", qualifiedByName = "mapToWealth")
    public abstract UserProfileDto buildUserProfileDto(User user, PortraitDto portrait, @Context String currentUserEmail);

    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "strToLocalDate")
    @Mapping(target = "mainCity", source = "cityId", qualifiedByName = "idToCity")
    @Mapping(target = "goals", source = "goal", qualifiedByName = "mapToGoalList")
    public abstract User dtoToUser(UserRegDto dto);

//    @Mapping(target = "picsCnt", source = ".", qualifiedByName = "mapPicsCnt")
//    @Mapping(target = "age", source = ".", qualifiedByName = "mapAge")
//    @Mapping(target = "status", source = ".", qualifiedByName = "mapLastActive")
//    @Mapping(target = "cities", source = ".", qualifiedByName = "mapToCityNames")
//    @Mapping(target = "premium", source = "user", qualifiedByName = "mapToPremium")
//    public abstract UserGalleryDto userToUserGalleryDto(User user);

//    public abstract UserEntityDto userToEntityDto(User user);

    @Named("mapToAutoPortrait")
    PortraitDto mapToAutoPortrait(PortraitDto dto) {

        return dto;
    }

    @Named("mapToUuid")
    UUID mapToUuid(User user) {

        return user.getUuidId();
    }

    @Named("mapToMainCity")
    CityDto mapToMainCity(User user) {

        City city = cityRepository.findById(user.getMainCity().getId())
                .orElseThrow(() -> new CityNotFoundException("Не могу найти город с ID " + user.getMainCity().getId()));

        return new CityDto().setId(city.getId()).setName(city.getName()).setAreaName(city.getArea().getName());
    }

    @Named("mapToSecondaryCities")
    List<CityDto> mapToSecondaryCities(User user) {

        List<CityDto> dtos = new ArrayList<>();

        for (City c : user.getSecondaryCities()) {

            City city = cityRepository.findById(c.getId())
                    .orElseThrow(() -> new CityNotFoundException("Не могу найти город с ID " + user.getMainCity().getId()));

            dtos.add(
                    new CityDto()
                            .setId(city.getId())
                            .setName(city.getName())
                            .setAreaName(city.getArea().getName())
            );
        }

        return dtos;
    }

//    @Named("mapToCity")
//    List<String> mapToCity(User user) {
//
//        if (user.getCities() == null) {
//            return new ArrayList<>();
//        }
//        return user.getCities().stream()
//                .map(City::getName)
//                .toList();
//    }

//    @Named("mapToCityNames")
//    List<String> mapToCityNames(User user) {
//
//        if (user.getCities() == null) {
//            return new ArrayList<>();
//        }
//        return user.getCities().stream()
//                .map(City::getName)
//                .toList();
//    }

    @Named("mapToWealth")
    Integer mapToWealth(User user) {

        if (user.getWealth() == null) return null;
        return user.getWealth().getId();
    }

    @Named("mapToSports")
    List<Integer> mapToSports(User user) {

        if (user.getSports() == null || user.getSports().isEmpty()) return null;
        return user.getSports().stream().map(Sports::getId).toList();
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

    @Named("mapToHouse")
    Integer mapToHouse(User user) {

        if (user.getHouse() == null) return null;
        return user.getHouse().getId();
    }

    @Named("mapToHair")
    Integer mapToHair(User user) {

        if (user.getHair() == null) return null;
        return user.getHair().getId();
    }

    @Named("mapToEyes")
    Integer mapToEyes(User user) {

        if (user.getEyes() == null) return null;
        return user.getEyes().getId();
    }

    @Named("mapToEducation")
    Integer mapToEducation(User user) {

        if (user.getEducation() == null) return null;
        return user.getEducation().getId();
    }

    @Named("mapToChildren")
    Integer mapToChildren(User user) {

        if (user.getChildren() == null) return null;
        return user.getChildren().getId();
    }

    @Named("mapToBodyType")
    Integer mapToBodyType(User user) {

        if (user.getBodyType() == null) return null;
        return user.getBodyType().getId();
    }

    @Named("mapToBodyFeatures")
    List<Integer> mapToBodyFeatures(User user) {

        if (user.getBodyFeatures() == null || user.getBodyFeatures().isEmpty()) return null;
        return user.getBodyFeatures().stream().map(BodyFeatures::getId).toList();
    }

    @Named("mapToAlcohol")
    Integer mapToAlcohol(User user) {

        if (user.getAlcohol() == null) return null;
        return user.getAlcohol().getId();
    }

    @Named("mapToAuto")
    Integer mapToAuto(User user) {

        if (user.getAuto() == null) return null;
        return user.getAuto().getId();
    }

    @Named("mapToPhoto")
    List<String> mapToPhoto(User user) {

        if (user.getUserPhotos() == null) {
            return new ArrayList<>();
        }
        return user.getUserPhotos().stream()
                .map(UserPhoto::getDir)
                .toList();
    }

    @Named("mapToPremium")
    boolean mapToPremium(User user) {

        return user.getPremium() != null && user.getPremium().isAfter(LocalDateTime.now());
    }

    @Named("mapToVip")
    boolean mapToVip(User user) {

        return user.getVip() != null && user.getVip().isAfter(LocalDateTime.now());
    }

    @Named("mapToGifts")
    List<ProfileGiftDto> mapToGifts(User user, @Context String currentUserEmail) {

        if (user.getGifts() == null) {
            return new ArrayList<>();
        }

        List<ProfileGiftDto> giftsList = new ArrayList<>();
        User currentUser = userRepository.findByEmail(currentUserEmail).orElse(new User().setId(-1L));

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

//    @Named("mapPicsCnt")
//    int mapPicsCnt(User user) {
//
//        if (user.getUserPhotos() == null) {
//            return 0;
//        }
//        return user.getUserPhotos().size();
//    }

    @Named("mapAge")
    int mapAge(User user) {

        if (user.getBirthDate() == null) {
            return 0;
        }
        return Period.between(user.getBirthDate(), LocalDate.now()).getYears();
    }

//    @Named("mapLastActive")
//    String mapLastActive(User user) {
//
//        if (user.getLastActive() == null) {
//            return LaEnum.OFFLINE.name();
//        }
//
//        long seconds = System.currentTimeMillis() / 1000 - user.getLastActive();
//
//        if (seconds <= 300) {
//            return LaEnum.ONLINE.name();
//        } else if (seconds <= 600) {
//            return LaEnum.WAS_JUST_NOW.name();
//        } else if (seconds <= 1800) {
//            return LaEnum.WAS_RECENTLY.name();
//        }
//        return LaEnum.OFFLINE.name();
//    }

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

    @Named("mapToIntGoalList")
    List<Integer> mapToIntGoalList(User user) {

        return user.getGoals().stream().map(Goal::getId).toList();
    }

    @Named("mapToZodiac")
    int mapToZodiac(User user) {

        return user.getZodiac().getId();
    }

    @Named("mapToAge")
    int mapToAge(LocalDate birthDate) {

        return Period.between(birthDate, LocalDate.now()).getYears();
    }

}