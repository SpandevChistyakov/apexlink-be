package com.spandev.dating.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.spandev.dating")
public class ElasticSearchConfig {
    // Spring Boot auto-configuration достаточно для большинства случаев
}
