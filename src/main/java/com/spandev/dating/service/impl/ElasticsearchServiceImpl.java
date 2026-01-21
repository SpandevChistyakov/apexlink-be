package com.spandev.dating.service.impl;

import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.service.iface.ElasticsearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.*;
import org.springframework.data.elasticsearch.core.query.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ElasticsearchServiceImpl implements ElasticsearchService {

    private final ElasticsearchTemplate elasticsearchTemplate;

    @Override
    public void bulkUpdateLastSeen(Map<UUID, Long> usersLastSeen) {
        if (usersLastSeen.isEmpty()) return;

        // 1. Ищем документы
        List<String> uuidStrings = usersLastSeen.keySet().stream()
                .map(UUID::toString)
                .collect(Collectors.toList());

        Criteria criteria = new Criteria("uuidId").in(uuidStrings);
        Query query = new CriteriaQuery(criteria)
                .setPageable(PageRequest.of(0, uuidStrings.size()));

        SearchHits<GalleryUser> hits = elasticsearchTemplate.search(query, GalleryUser.class);

        // 2. Обновляем объекты
        List<GalleryUser> toUpdate = new ArrayList<>();

        for (SearchHit<GalleryUser> hit : hits) {
            GalleryUser user = hit.getContent();
            UUID userId = UUID.fromString(user.getUuidId());
            Long newLastActive = usersLastSeen.get(userId);

            if (newLastActive != null) {
                user.setLastActive(newLastActive);
                toUpdate.add(user);
            }
        }

        // 3. Сохраняем пачкой
        if (!toUpdate.isEmpty()) {
            elasticsearchTemplate.save(toUpdate);
            log.info("Updated {} users in ES", toUpdate.size());
        }
    }
}