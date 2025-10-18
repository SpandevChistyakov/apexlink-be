package com.spandev.dating.mapper;

import com.spandev.dating.dto.LaEnum;
import com.spandev.dating.dto.gift.ProfileGiftDto;
import com.spandev.dating.dto.user.*;
import com.spandev.dating.entity.*;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Mapper(componentModel = "spring")
public abstract class UserMapper {

    @Autowired
    protected CityRepository cityRepository;

    @Autowired
    protected UserRepository userRepository;

    @Mapping(target = "id", source = "user", qualifiedByName = "mapToId")
    @Mapping(target = "city", source = "user", qualifiedByName = "mapToCity")
    @Mapping(target = "photo", source = "user", qualifiedByName = "mapToPhoto")
    @Mapping(target = "gifts", source = "user", qualifiedByName = "mapToGifts")
    @Mapping(target = "premium", source = "user", qualifiedByName = "mapToPremium")
    public abstract UserProfileDto buildUserProfileDto(User user, AutoPortrait portrait, @Context String currentUserLogin);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "city", source = "city", qualifiedByName = "idToCity")
    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "mapToDate")
    public abstract void updateUserFromDto(UserUpdDto dto, @MappingTarget User entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "city", source = "city", qualifiedByName = "idToCity")
    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "mapToDate")
    public abstract void updateRangeFromDto(UserUpdDto dto, @MappingTarget Range entity);

    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "strToLocalDate")
    @Mapping(target = "city", source = "cityId", qualifiedByName = "idToCity")
    @Mapping(target = "goals", source = "goal", qualifiedByName = "mapToGoalList")
    public abstract User dtoToUser(UserRegDto dto);

    @Mapping(target = "picsCnt", source = ".", qualifiedByName = "mapPicsCnt")
    @Mapping(target = "age", source = ".", qualifiedByName = "mapAge")
    @Mapping(target = "lastActive", source = ".", qualifiedByName = "mapLastActive")
    @Mapping(target = "city", source = ".", qualifiedByName = "mapCity")
    @Mapping(target = "premium", source = "user", qualifiedByName = "mapToPremium")
    public abstract UserGalleryDto userToUserGalleryDto(User user);

    public abstract UserEntityDto userToEntityDto(User user);

    @Named("mapToId")
    Long mapToId(User user) {

        return user.getId();
    }

    @Named("mapToCity")
    String mapToCity(User user) {

        return user.getCity().getName();
    }

    @Named("mapToPhoto")
    List<String> mapToPhoto(User user) {

        return user.getUserPhotos().stream().map(UserPhoto::getDir).toList();
    }

    @Named("mapToPremium")
    boolean mapToPremium(User user) {

        return user.getPremium().isAfter(LocalDateTime.now());
    }

    @Named("mapToGifts")
    List<ProfileGiftDto> mapToGifts(User user, @Context String currentUserLogin) {

        List<ProfileGiftDto> giftsList = new ArrayList<>();
        User currentUser = userRepository.findByLogin(currentUserLogin).orElse(new User().setId(-1L));

        for (Gift gift : user.getGifts()) {

            User fromUser = gift.getFromUser();
            boolean privateGift = gift.isPrivateGift();
            boolean anonymGift = gift.isAnonym();
            boolean anonymToAll = gift.isAnonymToAll();
            boolean msgSeen = gift.isMsgSeen();

            // Если подарок приватный и текущий пользователь не является владельцем профиля,
            // то подарок не показываем вообще
            if (privateGift && !Objects.equals(currentUser.getId(), user.getId())) {

                continue;
            }

            ProfileGiftDto dto = new ProfileGiftDto()
                    .setPrivateGift(privateGift)
                    .setAnonym(anonymGift)
                    .setMsgSeen(gift.isMsgSeen())
                    .setAnonymToAll(anonymToAll);

            // Если пользователь на своей странице
            if (Objects.equals(currentUser.getId(), user.getId())) {

                dto
                        .setFromUser(anonymGift ? -1L : fromUser.getId())
                        .setUserAvatarDir(anonymGift ? "anonym" : fromUser.getAvatarDir())
                        .setUserName(anonymGift ? "anonym" : fromUser.getName())
                        .setUserAge(anonymGift ? -1 : mapAge(fromUser))
                        .setMessage(gift.getMessage())
                        .setGiftId(gift.getGiftId())
                        .setGiftedAt(gift.getGiftedAt().toString());
            } else {

                dto
                        .setFromUser(anonymGift || anonymToAll ? -1L : fromUser.getId())
                        .setUserAvatarDir(anonymGift || anonymToAll ? "anonym" : fromUser.getAvatarDir())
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

        return cityRepository.findById(id).orElse(null);
    }

    LocalDate mapBirthDate(String date) {

        String datePart = date.substring(0, 10);
        return LocalDate.parse(datePart, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    @Named("mapPicsCnt")
    int mapPicsCnt(User user) {

        return user.getUserPhotos().size();
    }

    @Named("mapAge")
    int mapAge(User user) {

        return Period.between(user.getBirthDate(), LocalDate.now()).getYears();
    }

    @Named("mapLastActive")
    String mapLastActive(User user) {

        long seconds = Duration.between(user.getLastActive(), LocalDateTime.now()).toSeconds();

        if (seconds <= 300) {

            return LaEnum.ONLINE.name();
        } else if (seconds <= 600) {

            return LaEnum.WAS_JUST_NOW.name();
        } else if (seconds <= 1800) {

            return LaEnum.WAS_RECENTLY.name();
        }
        return LaEnum.OFFLINE.name();
    }

    @Named("mapCity")
    String mapCity(User user) {

        return user.getCity().getName();
    }

    @Named("mapToDate")
    LocalDate mapToDate(String date) {

        if (date == null || date.isBlank()) {
            return null;
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return LocalDate.parse(date, fmt);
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
    List<String> mapToGoalList(String goal) {

        List<String> goals = new ArrayList<>();
        goals.add(goal);

        return goals;
    }
}
