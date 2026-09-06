package com.spandev.dating.service.util;

import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.dto.user.UserGalleryUrlsDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.impl.CityCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class SearchUtil {

    private final UserUtil userUtil;

    private final CityCache cityCache;

    private final CityRepository cityRepository;

    private final UserCacheService userCacheService;

    public UserGalleryDto mapToGalleryDto(GalleryUser galleryUser) {

        Long lastActiveSeconds = getLastSeenTimestamp(galleryUser);
        Long lastActiveEpochMs = lastActiveSeconds * 1000;
        String status = userUtil.calculateOnlineStatus(lastActiveSeconds);
        UserGalleryUrlsDto urls = userCacheService.getUserGalleryUrlsFromCache(galleryUser);

        List<String> cities = new ArrayList<>();
        if (galleryUser.getSecondaryCities() != null) {
            for (int c : galleryUser.getSecondaryCities()) {
                String name = getCityName(c);
                cities.add(name);
            }
        }

        return new UserGalleryDto()
                .setUuidId(UUID.fromString(galleryUser.getUuidId()))
                .setName(galleryUser.getName())
                .setGender(galleryUser.getGender())
                .setPicsCnt(galleryUser.getPicsCnt())
                .setAge(calculateAgeFromString(String.valueOf(galleryUser.getBirthDate())))
                .setPremium(galleryUser.getPremium() > System.currentTimeMillis() / 1000)
                .setUrls(urls)
                .setMainCity(getCityName(galleryUser.getMainCity()))
                .setSecondaryCities(cities)
                .setStatus(status)
                .setLastActiveEpochMs(lastActiveEpochMs);
    }

    public String getCityName(int cityId) {

        String cityName = cityCache.getCityName(cityId);

        if (cityName == null || cityName.isEmpty()) {

            City c = cityRepository.findById((long) cityId).orElseThrow();
            cityName = c.getName();
            System.out.println("В кеше нет города " + cityName);
        }

        return cityName;
    }

    public Long getLastSeenTimestamp(GalleryUser user) {
        // Try Redis first
        Long cachedTimestamp = userUtil.getLastSeenLongFromCache(UUID.fromString(user.getUuidId()));
        if (cachedTimestamp != null) {
            return cachedTimestamp;
        }

        return user.getLastActive();
    }

    private int calculateAgeFromString(String birthDateStr) {

        if (birthDateStr == null || birthDateStr.trim().isEmpty()) {
            return 0;
        }

        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr);
            LocalDate now = LocalDate.now(ZoneId.of("UTC"));
            return Period.between(birthDate, now).getYears();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Упрощенный метод для добавления terms фильтра для списков Integer
     */
    public void addTermsFilter(List<String> filters, String fieldName, List<Integer> values) {

        if (values != null && !values.isEmpty()) {
            String valuesJson = values.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                    {"terms": {"%s": [%s]}}
                    """, fieldName, valuesJson);
            filters.add(filter);
        }
    }
}
