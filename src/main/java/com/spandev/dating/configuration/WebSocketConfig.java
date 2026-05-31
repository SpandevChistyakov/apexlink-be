package com.spandev.dating.configuration;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.spandev.dating.service.util.UserRightsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.List;

@Slf4j
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final UserRightsService userRightsService;

    @Value("${app.security.jwt.secret}")
    private String secretKey;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {

        config.enableSimpleBroker("/notificationTopic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();

        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {

        registration.taskExecutor()
                .corePoolSize(100)      // начальный размер пула
                .maxPoolSize(2000)      // максимум (должно хватить на всех)
                .queueCapacity(5000);   // на случай всплесков

        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {

                StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
                StompCommand command = accessor.getCommand();

                // 1. CONNECT - аутентификация
                if (StompCommand.CONNECT.equals(command)) {
                    log.debug("Processing CONNECT for session: {}", accessor.getSessionId());

                    List<String> auth = accessor.getNativeHeader("Authorization");
                    if (auth == null || auth.isEmpty()) {
                        log.error("No Authorization header for session: {}", accessor.getSessionId());
                        throw new MessagingException("Authorization header required");
                    }

                    String token = auth.getFirst();
                    String userUuid = validateAndGetUser(token);

                    if (userUuid == null) {
                        log.error("Invalid token for session: {}", accessor.getSessionId());
                        throw new MessagingException("Invalid token");
                    }

                    if (accessor.getSessionAttributes() == null) {
                        log.error("Session attributes are null for session: {}", accessor.getSessionId());
                        throw new MessagingException("Session initialization failed");
                    }

                    accessor.getSessionAttributes().put("userUuid", userUuid);
                    accessor.getSessionAttributes().put("authenticated", true);

                    log.info("User {} authenticated, session: {}", userUuid, accessor.getSessionId());
                }

                // 2. SUBSCRIBE - проверка прав
                if (StompCommand.SUBSCRIBE.equals(command)) {
                    log.debug("Processing SUBSCRIBE for session: {}", accessor.getSessionId());

                    Object userUuidObj = accessor.getSessionAttributes() != null
                            ? accessor.getSessionAttributes().get("userUuid")
                            : null;

                    if (userUuidObj == null) {
                        log.error("No userUuid in session for SUBSCRIBE: {}", accessor.getSessionId());
                        throw new MessagingException("Authentication required. Please reconnect.");
                    }

                    String userUuid = userUuidObj.toString();
                    String destination = accessor.getDestination();

                    log.info("SUBSCRIBE attempt: user={}, destination={}", userUuid, destination);

                    if (destination == null) {
                        log.error("No destination in SUBSCRIBE");
                        throw new MessagingException("Destination required");
                    }

                    // Проверка прав подписки
                    boolean allowed = isSubscriptionAllowed(userUuid, destination);

                    if (!allowed) {
                        log.warn("Subscription DENIED: user={}, destination={}", userUuid, destination);
                        throw new MessagingException("Unauthorized subscription to: " + destination);
                    }

                    log.info("Subscription ALLOWED: user={}, destination={}", userUuid, destination);
                }

                return message;
            }
        });
    }

    @Override
    public void configureClientOutboundChannel(ChannelRegistration registration) {

        registration.taskExecutor()
                .corePoolSize(100)
                .maxPoolSize(2000)
                .queueCapacity(5000);
    }

    /**
     * Проверка прав на подписку к топику
     */
    private boolean isSubscriptionAllowed(String userUuid, String destination) {

        if (userUuid == null || destination == null) {
            return false;
        }

        // 1. Личные топики - только владелец
        if (destination.matches("/notificationTopic/user/[^/]+/.+")) {
            String targetUserId = extractUserId(destination);
            boolean allowed = userUuid.equals(targetUserId);
            if (!allowed) {
                log.warn("User {} attempted to access other user's topic: {}", userUuid, targetUserId);
            }
            return allowed;
        }

        // 2. Админские/модераторские топики - проверяем права через сервис с кэшированием
        if (destination.startsWith("/notificationTopic/staff/") ||
                destination.startsWith("/notificationTopic/moderation/") ||
                destination.startsWith("/notificationTopic/support/")) {

            // Используем кэшированный метод из UserRightsService
            boolean hasRights = userRightsService.hasAdminRights(userUuid);

            if (!hasRights) {
                log.warn("User {} attempted to access admin topic: {}", userUuid, destination);
            }
            return hasRights;
        }

        // 3. Публичные топики
        if (destination.equals("/notificationTopic/broadcast")) {
            return true;
        }

        // 4. Неизвестный паттерн топика
        log.warn("Unknown destination pattern: {} from user {}", destination, userUuid);
        return false;
    }

    /**
     * Валидация JWT токена и извлечение UUID пользователя
     */
    private String validateAndGetUser(String accessToken) {

        try {
            String[] tokenParts = accessToken.split(" ");
            if (tokenParts.length != 2) {
                log.error("Invalid token format, expected 'Bearer <token>'");
                return null;
            }

            String token = tokenParts[1];

            DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(secretKey))
                    .withIssuer("apexlink.ru")
                    .build()
                    .verify(token);

            String userUuid = decodedJWT.getSubject();
            log.debug("Token validated for user: {}", userUuid);
            return userUuid;

        } catch (TokenExpiredException e) {
            log.error("Token expired: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Token validation error: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Извлечение UUID пользователя из destination топика
     * Пример: /notificationTopic/user/123/newMessage -> 123
     */
    private String extractUserId(String destination) {

        String[] parts = destination.split("/");
        if (parts.length >= 4) {
            return parts[3];
        }
        return null;
    }
}