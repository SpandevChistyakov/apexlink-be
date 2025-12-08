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

    @Value("${user.photos}")
    private String userPhotosPath;

    @Value("${service.img}")
    private String serviceImgPath;

    @Value("${service.models}")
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
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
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
        // Для user-photos: 1 час кэш (меняются часто)
        registry.addResourceHandler("/static/user-photos/**")
                .addResourceLocations("file:" + userPhotosPath + "/")
                .setCachePeriod(3600) // 1 час в секундах
                .setCacheControl(CacheControl.maxAge(1, TimeUnit.HOURS)
                        .cachePublic()
                        .mustRevalidate());

        // Для статических иконок и изображений: 1 год кэш
        registry.addResourceHandler("/static/img/**")
                .addResourceLocations("file:" + serviceImgPath + "/")
                .setCachePeriod(31536000) // 1 год в секундах
                .setCacheControl(CacheControl.maxAge(365, TimeUnit.DAYS)
                        .cachePublic()
                        .immutable()); // immutable - файлы не меняются

        // Для models: 1 год кэш
        registry.addResourceHandler("/static/models/**")
                .addResourceLocations("file:" + serviceModelsPath + "/")
                .setCachePeriod(31536000)
                .setCacheControl(CacheControl.maxAge(365, TimeUnit.DAYS)
                        .cachePublic()
                        .immutable());

        // Добавьте отдельный handler для иконок, если они в отдельной папке
        registry.addResourceHandler("/static/icons/**")
                .addResourceLocations("file:" + serviceImgPath + "/icons/")
                .setCachePeriod(31536000)
                .setCacheControl(CacheControl.maxAge(365, TimeUnit.DAYS)
                        .cachePublic()
                        .immutable());
    }

    // Дополнительно: добавьте фильтр для добавления заголовков
//    @Bean
//    public jakarta.servlet.Filter cacheControlFilter() {
//        return (request, response, chain) -> {
//            String uri = request.getRequestURI();
//
//            // Добавляем Cache-Control для статических файлов
//            if (uri.matches(".*\\.(svg|ico|png|jpg|jpeg|gif|webp|woff2|woff|ttf|css|js)$")) {
//                // Для immutable assets
//                if (uri.contains("/static/img/") ||
//                        uri.contains("/static/icons/") ||
//                        uri.contains("/static/models/")) {
//                    response.setHeader("Cache-Control", "public, max-age=31536000, immutable");
//                }
//                // Для user photos
//                else if (uri.contains("/static/user-photos/")) {
//                    response.setHeader("Cache-Control", "public, max-age=3600, must-revalidate");
//                }
//                // Убираем мешающие заголовки
//                response.setHeader("Pragma", null);
//                response.setHeader("Expires", null);
//            }
//
//            chain.doFilter(request, response);
//        };
//    }
}