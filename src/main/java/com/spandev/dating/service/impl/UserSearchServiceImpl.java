package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.search.SearchFilters;
import com.spandev.dating.search.UserSearchResponse;
import com.spandev.dating.service.iface.CityCache;
import com.spandev.dating.service.iface.UserSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserSearchServiceImpl implements UserSearchService {

    private final ElasticsearchOperations elasticsearchOperations;

    private final CityCache cityCache;

    private final CityRepository cityRepository;

    @Override
    public UserSearchResponse search(SearchFilters filters, String cursor, int size) {
        // 1. Строим запрос с курсором
        NativeQuery query = buildSearchQueryWithCursor(filters, cursor, size);

        // 2. Выполняем поиск
        SearchHits<GalleryUser> searchHits = elasticsearchOperations.search(query, GalleryUser.class);

        // 3. Маппим в DTO
        List<UserGalleryDto> users = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .map(this::mapToGalleryDto)
                .collect(Collectors.toList());

        // 4. Создаем курсор для следующей страницы
        String nextCursor = extractNextCursor(users);
        boolean hasMore = users.size() == size && nextCursor != null;

        return new UserSearchResponse(users, nextCursor, hasMore);
    }

//    private NativeQuery buildSearchQueryWithCursor(SearchFilters filters, String cursor, int size) {
//        Integer minAge = filters.getAge() != null ? filters.getAge().getMin() : null;
//        Integer maxAge = filters.getAge() != null ? filters.getAge().getMax() : null;
//        Integer minHeight = filters.getHeight() != null ? filters.getHeight().getMin() : null;
//        Integer maxHeight = filters.getHeight() != null ? filters.getHeight().getMax() : null;
//        Integer minWeight = filters.getWeight() != null ? filters.getWeight().getMin() : null;
//        Integer maxWeight = filters.getWeight() != null ? filters.getWeight().getMax() : null;
//
//        // Делаем baseJsonQuery final
//        final String baseJsonQuery = buildDynamicJsonQuery(
//                minAge, maxAge,
//                minHeight, maxHeight,
//                minWeight, maxWeight,
//                filters.getGender(), filters.getRegions(), filters.getCities(),
//                filters.getLanguages(), filters.getGoals(), filters.getInterests(),
//                filters.getRelations(), filters.getEducation(), filters.getActivities(),
//                filters.getIncomeLevels(), filters.getHomeStatuses(), filters.getCars(),
//                filters.getChildren(), filters.getPets(), filters.getAlcohol(),
//                filters.getSmoking(), filters.getBodyTypes(), filters.getSports(),
//                filters.getHairs(), filters.getEyes(), filters.getBodyFeatures()
//        );
//
//        // Создаем финальную переменную для использования в лямбде
//        final String finalJsonQuery;
//
//        if (cursor != null && !cursor.trim().isEmpty()) {
//            try {
//                long cursorTimestampMs = Long.parseLong(cursor);
//                long cursorTimestampSeconds = cursorTimestampMs / 1000;
//
//                String cursorFilter = String.format("""
//                    {"range": {"lastActive": {"lt": %d}}}
//                    """, cursorTimestampSeconds);
//
//                finalJsonQuery = baseJsonQuery.replace(
//                        "\"filter\": [",
//                        "\"filter\": [" + cursorFilter + ","
//                );
//            } catch (NumberFormatException e) {
//                throw new IllegalArgumentException("Invalid cursor format: " + cursor);
//            }
//        } else {
//            finalJsonQuery = baseJsonQuery;
//        }
//
//        Pageable pageable = PageRequest.of(0, size, Sort.by("lastActive").descending());
//
//        NativeQuery query = NativeQuery.builder()
//                .withQuery(q -> q.withJson(new StringReader(finalJsonQuery)))
//                .withPageable(pageable)
//                .build();
//
//        return query;
//    }

    private NativeQuery buildSearchQueryWithCursor(SearchFilters filters, String cursor, int size) {

        Integer minAge = filters.getAge() != null ? filters.getAge().getMin() : null;
        Integer maxAge = filters.getAge() != null ? filters.getAge().getMax() : null;
        Integer minHeight = filters.getHeight() != null ? filters.getHeight().getMin() : null;
        Integer maxHeight = filters.getHeight() != null ? filters.getHeight().getMax() : null;
        Integer minWeight = filters.getWeight() != null ? filters.getWeight().getMin() : null;
        Integer maxWeight = filters.getWeight() != null ? filters.getWeight().getMax() : null;

        // Делаем baseJsonQuery final
        final String baseJsonQuery = buildDynamicJsonQuery(
                minAge, maxAge,
                minHeight, maxHeight,
                minWeight, maxWeight,
                filters.getGender(), filters.getRegions(), filters.getCities(),
                filters.getLanguages(), filters.getGoals(), filters.getInterests(),
                filters.getRelations(), filters.getEducation(), filters.getActivities(),
                filters.getIncomeLevels(), filters.getHomeStatuses(), filters.getCars(),
                filters.getChildren(), filters.getPets(), filters.getAlcohol(),
                filters.getSmoking(), filters.getBodyTypes(), filters.getSports(),
                filters.getHairs(), filters.getEyes(), filters.getBodyFeatures()
        );

        // Создаем финальную переменную для использования в лямбде
        final String finalJsonQuery;

        if (cursor != null && !cursor.trim().isEmpty()) {
            try {
                long cursorTimestampMs = Long.parseLong(cursor);
                long cursorTimestampSeconds = cursorTimestampMs / 1000;

                String cursorFilter = String.format("""
                        {"range": {"lastActive": {"lt": %d}}}
                        """, cursorTimestampSeconds);

                finalJsonQuery = baseJsonQuery.replace(
                        "\"filter\": [",
                        "\"filter\": [" + cursorFilter + ","
                );
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid cursor format: " + cursor);
            }
        } else {
            finalJsonQuery = baseJsonQuery;
        }

        Pageable pageable = PageRequest.of(0, size, Sort.by("lastActive").descending());

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.withJson(new StringReader(finalJsonQuery)))
                .withPageable(pageable)
                .build();

        return query;
    }

    private String addCursorFilter(String baseJsonQuery, String cursor) {

        try {
            long cursorTimestamp = Long.parseLong(cursor);
            Instant cursorTime = Instant.ofEpochMilli(cursorTimestamp);

            String cursorFilter = String.format("""
                    {"range": {"lastOnline": {"lt": "%s"}}}
                    """, cursorTime.toString());

            // Вставляем курсорный фильтр в существующий bool query
            return baseJsonQuery.replace(
                    "\"filter\": [",
                    "\"filter\": [" + cursorFilter + ","
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid cursor format: " + cursor);
        }
    }

    private String extractNextCursor(List<UserGalleryDto> users) {

        if (users.isEmpty()) {
            return null;
        }

        // Берем lastActiveEpochMs последнего пользователя
        UserGalleryDto lastUser = users.get(users.size() - 1);
        return String.valueOf(lastUser.getLastActiveEpochMs());
    }

    private UserGalleryDto mapToGalleryDto(GalleryUser galleryUser) {

        Long lastActiveSeconds = galleryUser.getLastActive();
        Long lastActiveEpochMs = lastActiveSeconds * 1000;
        String status = calculateStatus(lastActiveSeconds);

        List<String> cities = new ArrayList<>();
        for (int c : galleryUser.getCities()) {
            String name = getCityName(c);
            cities.add(name);
        }

        return new UserGalleryDto()
                .setId(galleryUser.getId())
                .setLogin(galleryUser.getLogin())
                .setName(galleryUser.getName())
                .setGender(galleryUser.getGender())
                .setPicsCnt(galleryUser.getPicsCnt())
                .setAge(calculateAgeFromString(String.valueOf(galleryUser.getBirthDate())))
                .setPremium(galleryUser.getPremium() > System.currentTimeMillis() / 1000)
                .setAvatarDir(galleryUser.getAvatar())
                .setCities(cities)
                .setStatus(status)
                .setLastActiveEpochMs(lastActiveEpochMs);
    }

    private int calculateAgeFromString(String birthDateStr) {

        if (birthDateStr == null || birthDateStr.trim().isEmpty()) {
            return 0;
        }

        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr);
            LocalDate now = LocalDate.now();
            return Period.between(birthDate, now).getYears();
        } catch (Exception e) {
            return 0;
        }
    }

    private String calculateStatus(Long lastActiveSeconds) {

        if (lastActiveSeconds == null) {
            return "long time ago";
        }

        long currentTimeSeconds = Instant.now().getEpochSecond();
        long diffSeconds = currentTimeSeconds - lastActiveSeconds;
        long minutes = diffSeconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (minutes < 3) {
            return "online";
        } else if (minutes < 10) {
            return "was recently";
        } else if (hours < 1) {
            return "was " + minutes + " minutes ago";
        } else if (hours < 24) {
            return "was " + hours + " hours ago";
        } else if (days < 7) {
            return "was " + days + " days ago";
        } else if (days < 31) {
            return "was больше недели назад";
        } else {
            return "long time ago";
        }
    }

    private String buildDynamicJsonQuery(
            Integer fromYears, Integer toYears,
            Integer minHeight, Integer maxHeight,
            Integer minWeight, Integer maxWeight,
            String gender,
            List<Integer> regions,
            List<Integer> cities,
            List<String> languages,
            List<String> goals,
            List<String> interests,
            List<String> relations,
            List<String> education,
            List<String> activities,
            List<String> wealth,
            List<String> realEstate,
            List<String> auto,
            List<String> children,
            List<String> pets,
            List<String> alcohol,
            List<String> smoking,
            List<String> body,
            List<String> sports,
            List<String> hair,
            List<String> eyes,
            List<String> bodyFeatures) {

        StringBuilder sb = new StringBuilder();
        sb.append("""
            {
                "bool": {
                    "filter": [
            """);

        List<String> filters = new ArrayList<>();

        // Пол - добавляем только если задан и не пустой
        if (gender != null && !gender.trim().isEmpty()) {
            String genderFilter = String.format("""
                {"term": {"gender": "%s"}}
                """, escapeJson(gender));
            filters.add(genderFilter);
        }

        // Возраст - добавляем только если ОБА значения заданы
        if (fromYears != null && toYears != null) {
            // Рассчитываем точные даты
            LocalDate now = LocalDate.now();
            LocalDate maxBirthDate = now.minusYears(fromYears); // Самый молодой
            LocalDate minBirthDate = now.minusYears(toYears + 1).plusDays(1); // Самый старший

            String ageRange = String.format("""
        {"range": {"birthDate": {
            "gte": "%s",
            "lte": "%s"
        }}}
        """, minBirthDate.toString(), maxBirthDate.toString());
            filters.add(ageRange);

            System.out.println("Age filter: " + fromYears + "-" + toYears +
                    " -> " + minBirthDate + " to " + maxBirthDate);
        }

        // Рост - добавляем только если ОБА значения заданы
        if (minHeight != null && maxHeight != null) {
            String range = String.format("""
                {"range": {"height": {
                    "gte": %d,
                    "lte": %d
                }}}
                """, minHeight, maxHeight);
            filters.add(range);
        }

        // Вес - добавляем только если ОБА значения заданы
        if (minWeight != null && maxWeight != null) {
            String range = String.format("""
                {"range": {"weight": {
                    "gte": %d,
                    "lte": %d
                }}}
                """, minWeight, maxWeight);
            filters.add(range);
        }

        // Регион - только если не пустой массив
        if (regions != null && !regions.isEmpty()) {
            String regionsValues = regions.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            String regionsFilter = String.format("""
                {"terms": {"regions": [%s]}}
                """, regionsValues);
            filters.add(regionsFilter);
        }

        // Города - только если не пустой массив
        if (cities != null && !cities.isEmpty()) {
            String citiesValues = cities.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            String citiesFilter = String.format("""
                {"terms": {"cities": [%s]}}
                """, citiesValues);
            filters.add(citiesFilter);
        }

        // Языки
        if (languages != null && !languages.isEmpty()) {
            String valuesJson = languages.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"languages": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Цели
        if (goals != null && !goals.isEmpty()) {
            String valuesJson = goals.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"goals": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Интересы
        if (interests != null && !interests.isEmpty()) {
            String valuesJson = interests.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"interests": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Отношения
        if (relations != null && !relations.isEmpty()) {
            String valuesJson = relations.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"relations": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Образование
        if (education != null && !education.isEmpty()) {
            String valuesJson = education.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"education": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Активности
        if (activities != null && !activities.isEmpty()) {
            String valuesJson = activities.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"activities": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Уровень дохода
        if (wealth != null && !wealth.isEmpty()) {
            String valuesJson = wealth.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"wealth": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Недвижимость
        if (realEstate != null && !realEstate.isEmpty()) {
            String valuesJson = realEstate.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"realEstate": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Автомобили
        if (auto != null && !auto.isEmpty()) {
            String valuesJson = auto.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"auto": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Дети
        if (children != null && !children.isEmpty()) {
            String valuesJson = children.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"children": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Питомцы
        if (pets != null && !pets.isEmpty()) {
            String valuesJson = pets.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"pets": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Алкоголь
        if (alcohol != null && !alcohol.isEmpty()) {
            String valuesJson = alcohol.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"alcohol": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Курение
        if (smoking != null && !smoking.isEmpty()) {
            String valuesJson = smoking.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"smoking": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Тип телосложения
        if (body != null && !body.isEmpty()) {
            String valuesJson = body.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"body": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Спорт
        if (sports != null && !sports.isEmpty()) {
            String valuesJson = sports.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"sports": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Волосы
        if (hair != null && !hair.isEmpty()) {
            String valuesJson = hair.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"hair": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Глаза
        if (eyes != null && !eyes.isEmpty()) {
            String valuesJson = eyes.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"eyes": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Особенности тела
        if (bodyFeatures != null && !bodyFeatures.isEmpty()) {
            String valuesJson = bodyFeatures.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(","));
            String filter = String.format("""
                {"terms": {"bodyFeatures": [%s]}}
                """, valuesJson);
            filters.add(filter);
        }

        // Если фильтров нет вообще - возвращаем всех пользователей
        if (filters.isEmpty()) {
            filters.add("{\"match_all\": {}}");
        }

        sb.append(String.join(",", filters));
        sb.append("""
                    ]
                }
            }
            """);

        return sb.toString();
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\"", "\\\"")
                .replace("\\", "\\\\")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Новый метод - добавляет фильтр только если массив не пустой
    private void addTermsFilterIfNotEmpty(List<String> filters, String field, List<String> values) {

        if (values != null && !values.isEmpty()) {
            String termsJson = values.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(",", "{\"terms\": {\"" + field + "\": [", "]}"));
            filters.add(termsJson);
        }
        // Если values null или empty - ничего не добавляем
    }

    private void addTermsFilter(List<String> filters, String field, List<String> values) {

        if (values != null && !values.isEmpty()) {
            String termsJson = values.stream()
                    .map(v -> "\"" + escapeJson(v) + "\"")
                    .collect(Collectors.joining(",", "{\"terms\": {\"" + field + "\": [", "]}}"));
            filters.add(termsJson);
        }
    }

    private String getCityName(int cityId) {

        String cityName = cityCache.getCityName(cityId);

        if (cityName == null || cityName.isEmpty()) {

            City c = cityRepository.findById((long) cityId).orElseThrow();
            cityName = c.getName();
            System.out.println("В кеше нет города " + cityName);
        }

        return cityName;
    }
}