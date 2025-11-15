package com.spandev.dating.mapper;

import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.entity.User;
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
    @Mapping(target = "id", source = "id", qualifiedByName = "mapLongToString") // Явное преобразование
    @Mapping(target = "uuidId", source = "uuidId") // MapStruct сам сконвертит UUID в String
    public abstract GalleryUser userToGalleryUser(User user);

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
}