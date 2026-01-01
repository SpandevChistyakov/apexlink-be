package com.spandev.dating.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.static.models}")
    private String serviceModelsPath;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList(
                "https://localhost:3000",
                "https://127.0.0.1:3000",
                "https://192.168.0.51:3000",
                "http://localhost:3000",
                "http://127.0.0.1:3000",
                "http://192.168.0.51:3000"
        ));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "Cookie"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        // Добавляем заголовки для статики в CORS
        config.setExposedHeaders(Arrays.asList("Cache-Control", "ETag", "Last-Modified"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // Для models: 1 год кэш
        registry.addResourceHandler("/static/models/**")
                .addResourceLocations("file:" + serviceModelsPath + "/")
                .setCachePeriod(31536000)
                .setCacheControl(CacheControl.maxAge(365, TimeUnit.DAYS)
                        .cachePublic()
                        .immutable());

    }

}