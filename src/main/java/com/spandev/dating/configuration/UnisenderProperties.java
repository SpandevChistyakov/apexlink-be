package com.spandev.dating.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.unisender")
public record UnisenderProperties(
        String apiKey,
        Long listId,
        String senderNoreply,
        String senderNoreplyName,
        String senderSupport,
        String senderSupportName,
        String senderAdmin,
        String senderAdminName,
        String baseUrl
) {}