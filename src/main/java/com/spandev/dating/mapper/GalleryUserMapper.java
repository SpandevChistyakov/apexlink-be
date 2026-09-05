package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(config = CentralMapperConfig.class)
public abstract class GalleryUserMapper {

    @Mapping(target = "mainCity", source = ".", qualifiedByName = "mapToMainCity")
    @Mapping(target = "mainRegion", source = ".", qualifiedByName = "mapToMainRegion")
    @Mapping(target = "secondaryRegions", source = ".", qualifiedByName = "mapToSecondaryRegionList")
    @Mapping(target = "secondaryCities", source = ".", qualifiedByName = "mapToCityList")
    @Mapping(target = "premium", source = ".", qualifiedByName = "mapPremium")
    @Mapping(target = "picsCnt", source = ".", qualifiedByName = "mapPicsCnt")
    @Mapping(target = "id", source = "id", qualifiedByName = "mapLongToString")
    @Mapping(target = "uuidId", source = "uuidId")
    @Mapping(target = "height", source = "height")
    @Mapping(target = "goal", source = "goal", qualifiedByName = "mapToGoal")
    @Mapping(target = "gender", source = "gender", qualifiedByName = "mapToGender")
    @Mapping(target = "alcohol", source = "alcohol", qualifiedByName = "mapToAlcohol")
    @Mapping(target = "children", source = "children", qualifiedByName = "mapToChildren")
    @Mapping(target = "interests", source = "interests", qualifiedByName = "mapToInterests")
    @Mapping(target = "languages", source = "languages", qualifiedByName = "mapToLanguages")
    @Mapping(target = "pets", source = "pets", qualifiedByName = "mapToPets")
    @Mapping(target = "professions", source = "professions", qualifiedByName = "mapToProfessions")
    @Mapping(target = "smoking", source = "smoking", qualifiedByName = "mapToSmoking")
    @Mapping(target = "readinessStatuses", source = ".", qualifiedByName = "mapToReadinessStatuses")
    @Mapping(target = "partnerAgeFrom", source = "partnerAgeFrom")
    @Mapping(target = "partnerAgeTo", source = "partnerAgeTo")
    public abstract GalleryUser userToGalleryUser(User user);

    @Named("mapToSmoking")
    Integer mapToSmoking(Smoking smoking) {

        if (smoking == null) return null;
        return smoking.getId();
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

    @Named("mapToChildren")
    Integer mapToChildren(Children children) {

        if (children == null) return null;
        return children.getId();
    }

    @Named("mapToAlcohol")
    Integer mapToAlcohol(Alcohol alcohol) {

        if (alcohol == null) return null;
        return alcohol.getId();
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

    @Named("mapToSecondaryRegionList")
    List<Integer> mapToSecondaryRegionList(User user) {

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

        return user.getPremium() != null ? user.getPremium().getEpochSecond() : 0L;
    }

    @Named("mapPicsCnt")
    int mapPicsCnt(User user) {

        if (user.getUserPhotos() == null) return 0;
        return (int) user.getUserPhotos().stream()
                .filter(e -> FinalModerationStatus.APPROVED.equals(e.getFinalStatus()))
                .count();
    }

    @Named("mapLongToString")
    String mapLongToString(Long value) {

        return value != null ? value.toString() : null;
    }

    @Named("mapToGoal")
    int mapToGoals(Goal goal) {

        return goal.getId();
    }

    @Named("mapToGender")
    int mapToGender(Gender gender) {

        return gender.getId();
    }

    @Named("mapToReadinessStatuses")
    List<Integer> mapToReadinessStatuses(User user) {

        if (user.getReadinessStatuses() == null || user.getReadinessStatuses().isEmpty()) return null;
        return user.getReadinessStatuses().stream().map(ReadinessStatuses::getId).toList();
    }
}