package com.spandev.dating.configuration;

import com.spandev.dating.entity.GalleryUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ElasticsearchIndexInitializer {

    private final ElasticsearchOperations elasticsearchOperations;

    @EventListener(ApplicationReadyEvent.class)
    public void createIndexIfNotExists() {

        IndexOperations indexOps = elasticsearchOperations.indexOps(GalleryUser.class);

        if (!indexOps.exists()) {
            log.info("Создаю ElasticSearch index 'users'...");
            indexOps.create();
            indexOps.putMapping();
            log.info("Index 'users' успешно создан!");
        } else {
            log.info("Index 'users' уже существует");
        }
    }
}