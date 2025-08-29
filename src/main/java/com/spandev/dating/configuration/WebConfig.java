package com.spandev.dating.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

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

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // URL /user-photos/** будет мапиться на файловую систему userPhotosPath
        registry.addResourceHandler("/static/user-photos/**")
                .addResourceLocations("file:" + userPhotosPath + "/");

        registry.addResourceHandler("/static/img/**")
                .addResourceLocations("file:" + serviceImgPath + "/");

        registry.addResourceHandler("/static/models/**")
                .addResourceLocations("file:" + serviceModelsPath + "/");
    }

}
