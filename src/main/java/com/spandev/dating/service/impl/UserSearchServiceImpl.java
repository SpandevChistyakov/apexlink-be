package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.Gender;
import com.spandev.dating.enums.Goal;
import com.spandev.dating.search.SearchFilters;
import com.spandev.dating.search.UserSearchResponse;
import com.spandev.dating.service.iface.UserSearchService;
import com.spandev.dating.service.util.SearchUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.ONLINE_THRESHOLD_SECONDS;

@Service
@RequiredArgsConstructor
public class UserSearchServiceImpl implements UserSearchService {

    private final ElasticsearchOperations elasticsearchOperations;

    private final SearchUtil searchUtil;

    @Value("${app.founder-id}")
    private long founderId;

    @Override
    public UserSearchResponse search(SearchFilters filters, String cursor, int size, User currentUser) {

        if (currentUser != null && currentUser.getId() != founderId)
            filters.setGender(currentUser.getGender().equals(Gender.MALE) ? 2 : 1);

        // Если пользователь не аутентифицирован или у него не указан рост, то фильтр по росту удаляем
        if (currentUser == null || currentUser.getHeight() == null)
            filters.setHeight(null);

        // Если пользователь НЕ премиум, то удаляем все премиум фильтры
        if (currentUser == null || currentUser.getPremium().isBefore(Instant.now())) {

            filters
                    .setLanguages(null)
                    .setInterests(null)
                    .setProfessions(null);
        }

        // 1. Строим запрос с курсором
        NativeQuery query = buildSearchQueryWithCursor(filters, cursor, size);

        // 2. Выполняем поиск
        SearchHits<GalleryUser> searchHits = elasticsearchOperations.search(query, GalleryUser.class);

        // 3. Маппим в DTO
        List<UserGalleryDto> users = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .map(searchUtil::mapToGalleryDto)
                .collect(Collectors.toList());

        // 4. Создаем курсор для следующей страницы
        String nextCursor = extractNextCursor(users);
        boolean hasMore = users.size() == size && nextCursor != null;

        System.out.println("Search results: " + users.size() + " users, hasMore: " + hasMore + ", nextCursor: " + nextCursor);

        return new UserSearchResponse(users, nextCursor, hasMore);
    }

    private NativeQuery buildSearchQueryWithCursor(SearchFilters filters, String cursor, int size) {

        Integer minAge = filters.getAge() != null ? filters.getAge().getMin() : null;
        Integer maxAge = filters.getAge() != null ? filters.getAge().getMax() : null;

        Integer minHeight = filters.getHeight() != null ? filters.getHeight().getMin() : null;
        Integer maxHeight = filters.getHeight() != null ? filters.getHeight().getMax() : null;

        // Строим базовый JSON
        String baseJsonQuery = buildSimpleJsonQuery(
                minAge, maxAge,
                minHeight, maxHeight,
                filters.getIsOnline(),
                filters.getGender(),
                filters.getRegions(),
                filters.getCities(),
                filters.getReadinessStatuses(),
                filters.getLanguages(),
                filters.getGoal(),
                filters.getInterests(),
                filters.getProfessions(),
                filters.getChildren(),
                filters.getPets(),
                filters.getAlcohol(),
                filters.getSmoking()
        );

        // Добавляем курсорный фильтр если есть
        if (cursor != null && !cursor.trim().isEmpty()) {
            try {
                long cursorTimestampMs = Long.parseLong(cursor);
                long cursorTimestampSeconds = cursorTimestampMs / 1000;

                System.out.println("Using cursor: " + cursorTimestampSeconds + " (from ms: " + cursorTimestampMs + ")");

                String cursorFilter = String.format("""
                        {"range": {"lastActive": {"lt": %d}}}
                        """, cursorTimestampSeconds);

                // Вставляем курсорный фильтр в JSON
                baseJsonQuery = baseJsonQuery.replace(
                        "\"filter\": [",
                        "\"filter\": [" + cursorFilter + ","
                );

            } catch (Exception e) {
//                System.err.println("Error parsing cursor: " + cursor);
//                e.printStackTrace();
            }
        }

        System.out.println("Final query with cursor: " + (cursor != null));

        // Делаем final для использования в лямбде
        final String finalJsonQuery = baseJsonQuery;

        // СОРТИРОВКА: только по lastActive для корректной пагинации
        Pageable pageable = PageRequest.of(0, size, Sort.by("lastActive").descending());

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.withJson(new StringReader(finalJsonQuery)))
                .withPageable(pageable)
                .build();

        return query;
    }

    private String extractNextCursor(List<UserGalleryDto> users) {

        if (users.isEmpty()) {
            return null;
        }

        // Простой курсор на основе lastActive последнего пользователя
        UserGalleryDto lastUser = users.getLast();
        String cursor = String.valueOf(lastUser.getLastActiveEpochMs());

        System.out.println("Extracted cursor: " + cursor + " from user: " + lastUser.getName());

        return cursor;
    }

    private String buildSimpleJsonQuery(
            Integer fromYears, Integer toYears,
            Integer minHeight, Integer maxHeight,
            Boolean isOnline,
            int gender,
            List<Integer> regions,
            List<Integer> filterCities,
            List<Integer> readinessStatuses,
            List<Integer> languages,
            int goal,
            List<Integer> interests,
            List<Integer> professions,
            List<Integer> children,
            List<Integer> pets,
            List<Integer> alcohol,
            List<Integer> smoking) {

        StringBuilder sb = new StringBuilder();
        sb.append("""
                {
                    "bool": {
                        "filter": [
                """);

        List<String> filters = new ArrayList<>();

        // Online статус - добавляем только если задан и не пустой
        if (isOnline != null && isOnline) {
            long currentTimeSeconds = System.currentTimeMillis() / 1000;
            long thresholdMinutesAgo = currentTimeSeconds - ONLINE_THRESHOLD_SECONDS;

            String isOnlineFilter = String.format("""
                    {"range": {"lastActive": {"gte": %d}}}
                    """, thresholdMinutesAgo);
            filters.add(isOnlineFilter);
        }

        // Пол - добавляем только если задан и не пустой
        if (gender != 0) {
            String genderFilter = String.format("""
                    {"term": {"gender": %d}}
                    """, gender);
            filters.add(genderFilter);
        }

        if (goal != 9999 && Goal.hasId(goal)) {
            String goalFilter = String.format("""
                    {"term": {"goal": %d}}
                    """, goal);
            filters.add(goalFilter);
        }

        // Возраст - добавляем только если ОБА значения заданы
        if (fromYears != null && toYears != null) {
            LocalDate now = LocalDate.now(ZoneId.of("UTC"));
            LocalDate maxBirthDate = now.minusYears(fromYears);
            LocalDate minBirthDate = now.minusYears(toYears + 1).plusDays(1);
            String ageRange = String.format("""
                    {"range": {"birthDate": {
                        "gte": "%s",
                        "lte": "%s"
                    }}}
                    """, minBirthDate, maxBirthDate);
            filters.add(ageRange);
        }

        // Рост - добавляем только если ОБА значения заданы
        if (minHeight != null && maxHeight != null) {
            String heightRange = String.format("""
                    {"range": {"height": {
                        "gte": "%s",
                        "lte": "%s"
                    }}}
                    """, minHeight, maxHeight);
            filters.add(heightRange);
        }

        // РЕГИОНЫ ИЗ ФИЛЬТРА
        if (regions != null && !regions.isEmpty()) {
            String regionsValues = regions.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            String citiesFilter = String.format("""
                    {
                        "bool": {
                            "should": [
                                {"terms": {"mainRegion": [%s]}},
                                {"terms": {"secondaryRegions": [%s]}}
                            ],
                            "minimum_should_match": 1
                        }
                    }
                    """, regionsValues, regionsValues);
            filters.add(citiesFilter);
        }

        // ГОРОДА ИЗ ФИЛЬТРА - основная фильтрация по городам из поиска
        if (filterCities != null && !filterCities.isEmpty()) {
            String citiesValues = filterCities.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            String citiesFilter = String.format("""
                    {
                        "bool": {
                            "should": [
                                {"terms": {"mainCity": [%s]}},
                                {"terms": {"secondaryCities": [%s]}}
                            ],
                            "minimum_should_match": 1
                        }
                    }
                    """, citiesValues, citiesValues);
            filters.add(citiesFilter);
        }

        // Упрощенная генерация фильтров для списков Integer
        searchUtil.addTermsFilter(filters, "readinessStatuses", readinessStatuses);
        searchUtil.addTermsFilter(filters, "languages", languages);
        searchUtil.addTermsFilter(filters, "interests", interests);
        searchUtil.addTermsFilter(filters, "professions", professions);
        searchUtil.addTermsFilter(filters, "children", children);
        searchUtil.addTermsFilter(filters, "pets", pets);
        searchUtil.addTermsFilter(filters, "alcohol", alcohol);
        searchUtil.addTermsFilter(filters, "smoking", smoking);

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
}