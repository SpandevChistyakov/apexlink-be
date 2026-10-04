package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.search.IntegerRange;
import com.spandev.dating.search.SearchFilters;
import com.spandev.dating.search.UserSearchResponse;
import com.spandev.dating.service.iface.FeedSearchService;
import com.spandev.dating.service.util.SearchUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.spandev.dating.constant.Constants.ONLINE_THRESHOLD_SECONDS;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedSearchServiceImpl implements FeedSearchService {

    private final ElasticsearchOperations elasticsearchOperations;

    private final SearchUtil searchUtil;

    private final CityRepository cityRepository;

    private final UserRepository userRepository;

    @Override
    public UserSearchResponse feedSearch(User currentUser) {

        Set<UUID> seenUserIds = new HashSet<>();
        List<UserGalleryDto> allUsers = new ArrayList<>();
        int targetSize = 12;
        int attempt = 0;
        int maxAttempts = 4;

        SearchFilters filters = buildBaseFilters(currentUser);
        while (allUsers.size() < targetSize && attempt <= maxAttempts) {

            // 1. Строим фильтр
            filters = softBaseFilters(currentUser, filters, attempt);

            // 2. Строим запрос
            NativeQuery query = buildSearchQuery(filters, seenUserIds);

            // 3. Выполняем поиск
            SearchHits<GalleryUser> searchHits = elasticsearchOperations.search(query, GalleryUser.class);

            // 4. Маппим в DTO
            List<UserGalleryDto> newUsers = searchHits.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .map(searchUtil::mapToGalleryDto)
                    .filter(user -> !seenUserIds.contains(user.getUuidId()))
                    .toList();

            // 5. Добавляем новых пользователей
            int need = targetSize - allUsers.size();
            if (newUsers.size() > need) {
                allUsers.addAll(newUsers.subList(0, need));
            } else {
                allUsers.addAll(newUsers);
            }

            // 6. Запоминаем ID всех добавленных пользователей
            newUsers.stream()
                    .map(UserGalleryDto::getUuidId)
                    .forEach(seenUserIds::add);

            attempt++;
        }

        return new UserSearchResponse(allUsers, null, false);
    }

    @Override
    public UserSearchResponse feedSearchForNotAuth() {

        // 1. Создаём фильтр
        SearchFilters filters = new SearchFilters();

        // 2. Строим запрос
        NativeQuery query = buildSearchQuery(filters, null);

        // 3. Выполняем поиск
        SearchHits<GalleryUser> searchHits = elasticsearchOperations.search(query, GalleryUser.class);

        // 4. Маппим в DTO
        List<UserGalleryDto> users = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .map(searchUtil::mapToGalleryDto)
                .toList();

        return new UserSearchResponse(users, null, false);
    }

    private NativeQuery buildSearchQuery(SearchFilters filters, Set<UUID> seenUserIds) {

        Integer minAge = filters.getAge() != null ? filters.getAge().getMin() : null;
        Integer maxAge = filters.getAge() != null ? filters.getAge().getMax() : null;

        Integer minHeight = filters.getHeight() != null ? filters.getHeight().getMin() : null;
        Integer maxHeight = filters.getHeight() != null ? filters.getHeight().getMax() : null;

        // Строим базовый JSON
        String baseJsonQuery = buildSimpleJsonQuery(
                seenUserIds,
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

        // Делаем final для использования в лямбде
        final String finalJsonQuery = baseJsonQuery;

        // СОРТИРОВКА: только по lastActive для корректной пагинации
        Pageable pageable = PageRequest.of(0, 12, Sort.by("lastActive").descending());

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.withJson(new StringReader(finalJsonQuery)))
                .withPageable(pageable)
                .build();

        return query;
    }

    private String buildSimpleJsonQuery(
            Set<UUID> seenUserIds,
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

        // Если есть уже виденные пользователи — исключаем их
        if (seenUserIds != null && !seenUserIds.isEmpty()) {
            String excludeFilter = String.format("""
                    {"bool": {"must_not": {"terms": {"uuidId": [%s]}}}}
                    """, seenUserIds.stream()
                    .map(UUID::toString)
                    .map(id -> "\"" + id + "\"")
                    .collect(Collectors.joining(",")));
            filters.add(excludeFilter);
        }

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
        if (minHeight != null && maxHeight != null && (minHeight != 140 || maxHeight != 220)) {
            String heightRange = String.format("""
                    {
                        "bool": {
                            "should": [
                                {"range": {"height": {"gte": %s, "lte": %s}}},
                                {"bool": {"must_not": {"exists": {"field": "height"}}}}
                            ],
                            "minimum_should_match": 1
                        }
                    }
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
                                {"terms": {"mainCity": [%s]}}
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

    private SearchFilters softBaseFilters(User currentUser, SearchFilters filters, int attempt) {

        User user = userRepository.findByIdWithSecondaryCities(currentUser.getId()).orElseThrow();
        switch (attempt) {
            case 0:
                // Все фильтры: пол, возраст, город, цель, интересы, профессии, дети, животные, курение, алкоголь
                return filters;

            case 1:
                // Убираем: readinessStatuses, цель, pets, языки, город расширяем дополнительными городами
                // или, если доп городов нет, то областью основного
                List<Integer> allCities = new ArrayList<>();
                allCities.add(Math.toIntExact(user.getMainCity().getId()));

                if (!user.getSecondaryCities().isEmpty()) {
                    List<Integer> secondaryIds = user.getSecondaryCities().stream()
                            .map(e -> Math.toIntExact(e.getId()))
                            .toList();
                    allCities.addAll(secondaryIds);
                }

                filters.setCities(allCities);

                filters
                        .setReadinessStatuses(null)
                        .setGoal(9999)
                        .setPets(null)
                        .setLanguages(null);
                return filters;

            case 2:
                // Убираем: профессии, интересы. Город расширяем до области основного,
                // если это не было сделано на прошлом шаге
                if (!user.getSecondaryCities().isEmpty()) {

                    City mainCity = cityRepository.findByIdWithArea(user.getMainCity().getId());
                    List<Integer> regions = List.of(Math.toIntExact(mainCity.getArea().getId()));

                    filters
                            .setCities(null)
                            .setRegions(regions);
                }
                filters
                        .setProfessions(null)
                        .setInterests(null);
                return filters;

            case 3:
                // Убираем: дети, курение, алкоголь
                filters
                        .setChildren(null)
                        .setSmoking(null)
                        .setAlcohol(null);
                return filters;

            case 4:
                // Расширяем возраст на ±3 года
                int minAge = currentUser.getPartnerAgeFrom();
                int maxAge = currentUser.getPartnerAgeTo();
                int newMin = Math.max(18, minAge - 3);
                int newMax = Math.min(99, maxAge + 3);
                filters.setAge(new IntegerRange().setMin(newMin).setMax(newMax));
                return filters;

            default:

                return filters;
        }
    }

    private SearchFilters buildBaseFilters(User currentUser) {

        if (currentUser == null) return null;

        Gender gender = currentUser.getGender();

        int minHeight;
        int maxHeight;
        if (currentUser.getHeight() != null) {

            minHeight = Gender.MALE.equals(gender) ? 140 : currentUser.getHeight();
            maxHeight = Gender.MALE.equals(gender) ? currentUser.getHeight() : 220;
        } else {

            minHeight = 140;
            maxHeight = 220;
        }

        IntegerRange heightRange = new IntegerRange()
                .setMin(minHeight)
                .setMax(maxHeight);

        List<Integer> mainCityId = List.of(Math.toIntExact(currentUser.getMainCity().getId()));

        List<Integer> readinessStatuses = new ArrayList<>();
        if (currentUser.getReadinessStatuses() != null && !currentUser.getReadinessStatuses().isEmpty()) {

            readinessStatuses = getReadinessStatusesList(currentUser.getReadinessStatuses());
        }

        List<Integer> children = new ArrayList<>();
        if (currentUser.getChildren() != null && !Children.NA.equals(currentUser.getChildren())) {

            children = getChildrenList(currentUser.getChildren());
        }

        List<Integer> pets = new ArrayList<>();
        if (currentUser.getPets() != null && !Pets.NA.equals(currentUser.getPets())) {

            pets = getPetsList(currentUser.getPets());
        }

        List<Integer> smoking = new ArrayList<>();
        if (currentUser.getSmoking() != null && !Smoking.NA.equals(currentUser.getSmoking())) {

            smoking = getSmokingList(currentUser.getSmoking());
        }

        List<Integer> alcohol = new ArrayList<>();
        if (currentUser.getAlcohol() != null && !Alcohol.NA.equals(currentUser.getAlcohol())) {

            alcohol = getAlcoholList(currentUser.getAlcohol());
        }

        List<Integer> languages = new ArrayList<>();
        if (currentUser.getLanguages() != null && !currentUser.getLanguages().isEmpty()) {

            languages = currentUser.getLanguages().stream().map(Languages::getId).toList();
        }

        List<Integer> interests = new ArrayList<>();
        if (currentUser.getInterests() != null && !currentUser.getInterests().isEmpty()) {

            interests = currentUser.getInterests().stream().map(Interests::getId).toList();
        }

        List<Integer> professions = new ArrayList<>();
        if (currentUser.getProfessions() != null && !currentUser.getProfessions().isEmpty()) {

            professions = currentUser.getProfessions().stream().map(Professions::getId).toList();
        }

        int minAge = currentUser.getPartnerAgeFrom();
        int maxAge = currentUser.getPartnerAgeTo();
//        int newMin = Math.max(18, minAge - 3);
//        int newMax = Math.min(99, maxAge + 3);

        return new SearchFilters()
                .setGender(Gender.MALE.equals(gender) ? Gender.FEMALE.getId() : Gender.MALE.getId())
                .setAge(new IntegerRange().setMin(minAge).setMax(maxAge))
                .setHeight(heightRange)
                .setIsOnline(null)
                .setCities(mainCityId)
                .setReadinessStatuses(readinessStatuses)
                .setGoal(currentUser.getGoal().getId())
                .setChildren(children)
                .setPets(pets)
                .setSmoking(smoking)
                .setAlcohol(alcohol)
                .setLanguages(languages)
                .setInterests(interests)
                .setProfessions(professions);
    }

    private List<Integer> getChildrenList(Children children) {

        Children _1 = Children.NONE_AND_DOES_NOT_WANT;
        Children _2 = Children.NONE_AND_SEEKS_WITHOUT_CHILDREN;
        Children _3 = Children.POSSIBLE_IN_FUTURE;
        Children _4 = Children.HAS_AND_WANTS_MORE;
        Children _5 = Children.HAS_AND_DOES_NOT_WANT_MORE;
        Children _6 = Children.NA;

        if (Children.NONE_AND_DOES_NOT_WANT.equals(children)) {
            return Stream.of(_1, _2, _5, _6).map(Children::getId).toList();
        } else if (Children.NONE_AND_SEEKS_WITHOUT_CHILDREN.equals(children)) {
            return Stream.of(_1, _2, _3, _6).map(Children::getId).toList();
        } else if (Children.POSSIBLE_IN_FUTURE.equals(children)) {
            return Stream.of(_2, _3, _4, _6).map(Children::getId).toList();
        } else if (Children.HAS_AND_WANTS_MORE.equals(children)) {
            return Stream.of(_3, _4, _6).map(Children::getId).toList();
        } else if (Children.HAS_AND_DOES_NOT_WANT_MORE.equals(children)) {
            return Stream.of(_1, _5, _6).map(Children::getId).toList();
        } else {
            return List.of();
        }
    }

    private List<Integer> getPetsList(Pets pets) {

        Pets _1 = Pets.NONE;
        Pets _2 = Pets.NONE_AND_DOES_NOT_WANT;
        Pets _3 = Pets.CAT;
        Pets _4 = Pets.DOG;
        Pets _5 = Pets.VARIOUS;
        Pets _6 = Pets.NA;

        if (Pets.NONE_AND_DOES_NOT_WANT.equals(pets)) {

            return Stream.of(_1, _2, _6).map(Pets::getId).toList();
        } else {

            return Stream.of(_1, _2, _3, _4, _5, _6).map(Pets::getId).toList();
        }
    }

    private List<Integer> getSmokingList(Smoking smoking) {

        Smoking _1 = Smoking.ANTI_SMOKING;
        Smoking _2 = Smoking.NON_SMOKER_BUT_TOLERANT;
        Smoking _3 = Smoking.OCCASIONAL_SMOKER;
        Smoking _4 = Smoking.E_CIGARETTE_SMOKER;
        Smoking _5 = Smoking.REGULAR_SMOKER;
        Smoking _6 = Smoking.NA;

        if (Smoking.ANTI_SMOKING.equals(smoking)) {

            return Stream.of(_1, _2, _6).map(Smoking::getId).toList();
        } else if (Smoking.NON_SMOKER_BUT_TOLERANT.equals(smoking)) {

            return Stream.of(_1, _2, _3, _4, _5, _6).map(Smoking::getId).toList();
        } else if (Smoking.OCCASIONAL_SMOKER.equals(smoking) ||
                Smoking.E_CIGARETTE_SMOKER.equals(smoking) ||
                Smoking.REGULAR_SMOKER.equals(smoking)) {

            return Stream.of(_2, _3, _4, _5, _6).map(Smoking::getId).toList();
        } else {

            return Stream.of(_1, _2, _3, _4, _5, _6).map(Smoking::getId).toList();
        }
    }

    private List<Integer> getAlcoholList(Alcohol alcohol) {

        Alcohol _1 = Alcohol.ANTI_ALCOHOL;
        Alcohol _2 = Alcohol.NON_DRINKER_BUT_TOLERANT;
        Alcohol _3 = Alcohol.OCCASIONAL_DRINKER;
        Alcohol _4 = Alcohol.NA;

        if (Alcohol.ANTI_ALCOHOL.equals(alcohol)) {

            return Stream.of(_1, _2, _4).map(Alcohol::getId).toList();
        } else if (Alcohol.NON_DRINKER_BUT_TOLERANT.equals(alcohol)) {

            return Stream.of(_1, _2, _3, _4).map(Alcohol::getId).toList();
        } else if (Alcohol.OCCASIONAL_DRINKER.equals(alcohol)) {

            return Stream.of(_2, _3, _4).map(Alcohol::getId).toList();
        } else {

            return Stream.of(_1, _2, _3, _4).map(Alcohol::getId).toList();
        }
    }

    private List<Integer> getReadinessStatusesList(List<ReadinessStatuses> statuses) {

        ReadinessStatuses _1 = ReadinessStatuses.COFFEE;
        ReadinessStatuses _2 = ReadinessStatuses.WALK;
        ReadinessStatuses _3 = ReadinessStatuses.DINNER;
        ReadinessStatuses _4 = ReadinessStatuses.RUN;
        ReadinessStatuses _5 = ReadinessStatuses.BICYCLE;
        ReadinessStatuses _6 = ReadinessStatuses.CHAT;
        ReadinessStatuses _7 = ReadinessStatuses.MUSEUM;
        ReadinessStatuses _8 = ReadinessStatuses.CINEMA;
        ReadinessStatuses _9 = ReadinessStatuses.PHONE;
        ReadinessStatuses _10 = ReadinessStatuses.BOARDGAMES;
        ReadinessStatuses _11 = ReadinessStatuses.CONCERT;
        ReadinessStatuses _12 = ReadinessStatuses.FRIENDLY_MEETING;
        ReadinessStatuses _13 = ReadinessStatuses.NA;

        List<Integer> resList = new ArrayList<>();

        if (statuses.contains(_13)) {

            List<Integer> list = Stream.of(_1, _2, _3, _4, _5, _6, _7, _8, _9, _10, _11, _12, _13)
                    .map(ReadinessStatuses::getId).toList();
            resList.addAll(list);
            return resList;
        }

        if (statuses.contains(_1) || statuses.contains(_2) || statuses.contains(_3) || statuses.contains(_12)) {

            List<Integer> list = Stream.of(_1, _2, _3, _12, _13).map(ReadinessStatuses::getId).toList();
            resList.addAll(list);
        }
        if (statuses.contains(_4) || statuses.contains(_5)) {

            List<Integer> list = Stream.of(_4, _5, _13).map(ReadinessStatuses::getId).toList();
            resList.addAll(list);
        }
        if (statuses.contains(_6) || statuses.contains(_9)) {

            List<Integer> list = Stream.of(_6, _9, _13).map(ReadinessStatuses::getId).toList();
            resList.addAll(list);
        }
        if (statuses.contains(_7) || statuses.contains(_8) || statuses.contains(_11)) {

            List<Integer> list = Stream.of(_7, _8, _11, _13).map(ReadinessStatuses::getId).toList();
            resList.addAll(list);
        }
        if (statuses.contains(_10)) {

            List<Integer> list = Stream.of(_10, _13).map(ReadinessStatuses::getId).toList();
            resList.addAll(list);
        }

        return resList;
    }
}
