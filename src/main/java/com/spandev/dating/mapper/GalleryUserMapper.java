package com.spandev.dating.mapper;

import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public abstract class GalleryUserMapper {

    @Mapping(target = "mainCity", source = ".", qualifiedByName = "mapToMainCity")
    @Mapping(target = "mainRegion", source = ".", qualifiedByName = "mapToMainRegion")
    @Mapping(target = "secondaryRegions", source = ".", qualifiedByName = "mapToRegionList")
    @Mapping(target = "secondaryCities", source = ".", qualifiedByName = "mapToCityList")
    @Mapping(target = "premium", source = ".", qualifiedByName = "mapPremium")
    @Mapping(target = "vip", source = ".", qualifiedByName = "mapVip")
    @Mapping(target = "picsCnt", source = ".", qualifiedByName = "mapPicsCnt")
    @Mapping(target = "id", source = "id", qualifiedByName = "mapLongToString")
    @Mapping(target = "uuidId", source = "uuidId")
    @Mapping(target = "goals", source = "goals", qualifiedByName = "mapToGoals")
    @Mapping(target = "zodiac", source = "zodiac", qualifiedByName = "mapToZodiac")
    @Mapping(target = "alcohol", source = "alcohol", qualifiedByName = "mapToAlcohol")
    @Mapping(target = "auto", source = "auto", qualifiedByName = "mapToAuto")
    @Mapping(target = "bodyFeatures", source = "bodyFeatures", qualifiedByName = "mapToBodyFeatures")
    @Mapping(target = "bodyType", source = "bodyType", qualifiedByName = "mapToBodyType")
    @Mapping(target = "children", source = "children", qualifiedByName = "mapToChildren")
    @Mapping(target = "education", source = "education", qualifiedByName = "mapToEducation")
    @Mapping(target = "eyes", source = "eyes", qualifiedByName = "mapToEyes")
    @Mapping(target = "hair", source = "hair", qualifiedByName = "mapToHair")
    @Mapping(target = "house", source = "house", qualifiedByName = "mapToHouse")
    @Mapping(target = "interests", source = "interests", qualifiedByName = "mapToInterests")
    @Mapping(target = "languages", source = "languages", qualifiedByName = "mapToLanguages")
    @Mapping(target = "pets", source = "pets", qualifiedByName = "mapToPets")
    @Mapping(target = "professions", source = "professions", qualifiedByName = "mapToProfessions")
    @Mapping(target = "relations", source = "relations", qualifiedByName = "mapToRelations")
    @Mapping(target = "smoking", source = "smoking", qualifiedByName = "mapToSmoking")
    @Mapping(target = "sports", source = "sports", qualifiedByName = "mapToSports")
    @Mapping(target = "wealth", source = "wealth", qualifiedByName = "mapToWealth")
    @Mapping(target = "partnerAgeFrom", source = "partnerAgeFrom")
    @Mapping(target = "partnerAgeTo", source = "partnerAgeTo")
    public abstract GalleryUser userToGalleryUser(User user);

    @Named("mapToWealth")
    Integer mapToWealth(Wealth wealth) {

        if (wealth == null) return null;
        return wealth.getId();
    }

    @Named("mapToSports")
    List<Integer> mapToSports(List<Sports> sports) {

        if (sports == null || sports.isEmpty()) return null;
        return sports.stream().map(Sports::getId).toList();
    }

    @Named("mapToSmoking")
    Integer mapToSmoking(Smoking smoking) {

        if (smoking == null) return null;
        return smoking.getId();
    }

    @Named("mapToRelations")
    Integer mapToRelations(Relations relations) {

        if (relations == null) return null;
        return relations.getId();
    }

    @Named("mapToProfessions")
    List<Integer> mapToProfessions(List<Professions> professions) {

        if (professions == null || professions.isEmpty()) return null;
        return professions.stream().map(Professions::getId).toList();
    }

    @Named("mapToPets")
    Integer mapToPets(Pets pets) {

        if (pets == null) return null;
        return pets.getId();
    }

    @Named("mapToLanguages")
    List<Integer> mapToLanguages(List<Languages> languages) {

        if (languages == null || languages.isEmpty()) return null;
        return languages.stream().map(Languages::getId).toList();
    }

    @Named("mapToInterests")
    List<Integer> mapToInterests(List<Interests> interests) {

        if (interests == null || interests.isEmpty()) return null;
        return interests.stream().map(Interests::getId).toList();
    }

    @Named("mapToHouse")
    Integer mapToHouse(House house) {

        if (house == null) return null;
        return house.getId();
    }

    @Named("mapToHair")
    Integer mapToHair(Hair hair) {

        if (hair == null) return null;
        return hair.getId();
    }

    @Named("mapToEyes")
    Integer mapToEyes(Eyes eyes) {

        if (eyes == null) return null;
        return eyes.getId();
    }

    @Named("mapToEducation")
    Integer mapToEducation(Education education) {

        if (education == null) return null;
        return education.getId();
    }

    @Named("mapToChildren")
    Integer mapToChildren(Children children) {

        if (children == null) return null;
        return children.getId();
    }

    @Named("mapToBodyType")
    Integer mapToBodyType(BodyType bodyType) {

        if (bodyType == null) return null;
        return bodyType.getId();
    }

    @Named("mapToBodyFeatures")
    List<Integer> mapToBodyFeatures(List<BodyFeatures> features) {

        if (features == null || features.isEmpty()) return null;
        return features.stream().map(BodyFeatures::getId).toList();
    }

    @Named("mapToAlcohol")
    Integer mapToAlcohol(Alcohol alcohol) {

        if (alcohol == null) return null;
        return alcohol.getId();
    }

    @Named("mapToAuto")
    Integer mapToAuto(Auto auto) {

        if (auto == null) return null;
        return auto.getId();
    }

    @Named("mapToMainCity")
    Integer mapToMainCity(User user) {

        if (user.getMainCity() == null) {
            throw new RuntimeException();
        }
        return Math.toIntExact(user.getMainCity().getId());
    }

    @Named("mapToMainRegion")
    Integer mapToMainRegion(User user) {

        if (user.getMainCity() == null) {
            throw new RuntimeException();
        }
        return Math.toIntExact(user.getMainCity().getArea().getId());
    }

    @Named("mapToRegionList")
    List<Integer> mapToRegionList(User user) {

        if (user.getSecondaryCities() == null || user.getSecondaryCities().isEmpty()) {
            return new ArrayList<>();
        }
        return user.getSecondaryCities().stream()
                .map(city -> Math.toIntExact(city.getArea().getId()))
                .distinct()
                .collect(Collectors.toList());
    }

    @Named("mapToCityList")
    List<Integer> mapToCityList(User user) {

        if (user.getSecondaryCities() == null || user.getSecondaryCities().isEmpty()) {
            return new ArrayList<>();
        }
        return user.getSecondaryCities().stream()
                .map(c -> Math.toIntExact(c.getId()))
                .toList();
    }

    @Named("mapPremium")
    Long mapPremium(User user) {

        return user.getPremium() != null ? user.getPremium().toEpochSecond(ZoneOffset.UTC) : 0L;
    }

    @Named("mapVip")
    Long mapVip(User user) {

        return user.getVip() != null ? user.getVip().toEpochSecond(ZoneOffset.UTC) : 0L;
    }

    @Named("mapPicsCnt")
    int mapPicsCnt(User user) {

        return user.getUserPhotos() != null ? user.getUserPhotos().size() : 0;
    }

    @Named("mapLongToString")
    String mapLongToString(Long value) {

        return value != null ? value.toString() : null;
    }

    @Named("mapToGoals")
    List<Integer> mapToGoals(List<Goal> goals) {

        if (goals == null || goals.isEmpty()) return null;
        return goals.stream().map(Goal::getId).toList();
    }

    @Named("mapToZodiac")
    Integer mapToZodiac(ZodiacSign zodiacSign) {

        return zodiacSign != null ? zodiacSign.getId() : null;
    }
}