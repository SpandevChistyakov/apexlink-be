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

    @Mapping(target = "regions", source = ".", qualifiedByName = "mapToRegionList")
    @Mapping(target = "cities", source = ".", qualifiedByName = "mapToCityList")
    @Mapping(target = "premium", source = ".", qualifiedByName = "mapPremium")
    @Mapping(target = "vip", source = ".", qualifiedByName = "mapVip")
    @Mapping(target = "picsCnt", source = ".", qualifiedByName = "mapPicsCnt")
    public abstract GalleryUser userToGalleryUser(User user);

    @Named("mapToRegionList")
    List<Integer> mapToRegionList(User user) {

        if (user.getCities() == null || user.getCities().isEmpty()) {
            return new ArrayList<>();
        }
        return user.getCities().stream()
                .map(city -> Math.toIntExact(city.getArea().getId())).distinct()
                .collect(Collectors.toList());
    }

    @Named("mapToCityList")
    List<Integer> mapToCityList(User user) {

        if (user.getCities() == null || user.getCities().isEmpty()) {
            return new ArrayList<>();
        }
        return user.getCities().stream()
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

}