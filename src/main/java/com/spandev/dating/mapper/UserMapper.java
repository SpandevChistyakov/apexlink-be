package com.spandev.dating.mapper;

import com.spandev.dating.dto.LaEnum;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.gift.ProfileGiftDto;
import com.spandev.dating.dto.user.UserEntityDto;
import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.Gift;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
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
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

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

    //    @Mapping(target = "cities", source = "user", qualifiedByName = "mapToCity")
    @Mapping(target = "mainCity", ignore = true)
    @Mapping(target = "secondaryCities", ignore = true)
    @Mapping(target = "userPhotos", source = "user", qualifiedByName = "mapToPhoto")
    @Mapping(target = "gifts", source = "user", qualifiedByName = "mapToGifts")
    @Mapping(target = "premium", source = "user", qualifiedByName = "mapToPremium")
    @Mapping(target = "vip", source = "user", qualifiedByName = "mapToVip")
    @Mapping(target = "autoPortrait", source = "portrait", qualifiedByName = "mapToAutoPortrait")
    @Mapping(target = "activities", source = "user.activities")
    @Mapping(target = "age", source = "user.birthDate", qualifiedByName = "mapToAge")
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

    public abstract UserEntityDto userToEntityDto(User user);

    @Named("mapToAutoPortrait")
    PortraitDto mapToAutoPortrait(PortraitDto dto) {

        return dto;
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
    List<String> mapToGoalList(String goal) {

        if (goal == null || goal.isBlank()) {
            return new ArrayList<>();
        }
        return List.of(goal);
    }

    @Named("mapToAge")
    int mapToAge(LocalDate birthDate) {

        return Period.between(birthDate, LocalDate.now()).getYears();
    }

}