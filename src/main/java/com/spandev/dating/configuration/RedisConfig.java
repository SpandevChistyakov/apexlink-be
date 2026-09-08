package com.spandev.dating.configuration;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static com.spandev.dating.constant.RedisKey.CHAT_MUTE_INTERVAL;
import static com.spandev.dating.constant.RedisKey.USER_GALLERY_URLS;

@Slf4j
@Configuration
public class RedisConfig {

    @Value("${spring.data.redis.host}")
    private String redisHost;

    @Value("${spring.data.redis.port}")
    private int redisPort;

    @Value("${spring.data.redis.password}")
    private String redisPassword;

    @Value("${app.cache.default-ttl}")
    private int defaultTtl;

    @Value("${app.cache.profiles-ttl}")
    private int profilesTtl;

    @Value("${app.cache.cities-ttl}")
    private int citiesTtl;

    @Value("${app.cache.video-url-ttl}")
    private int videoUrlTtl;

    @Value("${app.cache.interaction-url-ttl}")
    private int interactionUrls;

    @Value("${app.cache.ticket-messages-cnt-ttl}")
    private int ticketMessagesCntTtl;

    @Value("${app.cache.notifications-cnt-ttl}")
    private int notificationsCntTtl;

    @Value("${app.cache.thumbnail-avatar-url-ttl}")
    private int thumbnailAvatarUrlTtl;

    @Value("${app.cache.message-reaction-map-ttl}")
    private int messageReactionMapTtl;

    @Value("${app.cache.global-sound-settings-ttl}")
    private int globalSoundSettingsTtl;

    @Value("${app.cache.chat-mute-interval-ttl}")
    private int chatMuteIntervalTtl;

    @Value("${app.cache.user-gallery-urls-ttl}")
    private int userGalleryUrlsTtl;

    @Bean
    public JedisConnectionFactory jedisConnectionFactory() {

        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisHost);
        config.setPort(redisPort);
        config.setPassword(redisPassword);

        log.info("Создаю Redis подключение к {}:{}", config.getHostName(), config.getPort());
        return new JedisConnectionFactory(config);
    }

    @Bean
    public <T> RedisTemplate<String, T> redisTemplate() {

        log.info("Создаю RedisTemplate...");

        RedisTemplate<String, T> template = new RedisTemplate<>();
        template.setConnectionFactory(jedisConnectionFactory());

        ObjectMapper objectMapper = createObjectMapper();

        GenericJackson2JsonRedisSerializer serializer =
                new GenericJackson2JsonRedisSerializer(objectMapper);

        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        log.info("RedisTemplate создан с JavaTimeModule");
        return template;
    }

    @Bean
    public CacheManager stringListCacheManager(RedisConnectionFactory connectionFactory) {

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // БЕЗ полиморфной сериализации
        GenericJackson2JsonRedisSerializer serializer =
                new GenericJackson2JsonRedisSerializer(objectMapper);

        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(messageReactionMapTtl))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(serializer)
                );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .withInitialCacheConfigurations(Map.of(
                        "messageReactionMap", config
                ))
                .build();
    }

    @Bean
    @Primary
    public CacheManager cacheManager() {

        log.info("Создаю CacheManager...");

        ObjectMapper objectMapper = createObjectMapper();

        GenericJackson2JsonRedisSerializer serializer =
                new GenericJackson2JsonRedisSerializer(objectMapper);

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(defaultTtl))
                .disableCachingNullValues()
                .prefixCacheNameWith("apex:")
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(serializer));

        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        cacheConfigs.put("profiles", defaultConfig.entryTtl(Duration.ofSeconds(profilesTtl)));
        cacheConfigs.put("cityValidation", defaultConfig.entryTtl(Duration.ofSeconds(citiesTtl)));
        cacheConfigs.put("citySearch", defaultConfig.entryTtl(Duration.ofSeconds(citiesTtl)));
        cacheConfigs.put("ticketMessagesCnt", defaultConfig.entryTtl(Duration.ofSeconds(ticketMessagesCntTtl)));
        cacheConfigs.put("notificationsCnt", defaultConfig.entryTtl(Duration.ofSeconds(notificationsCntTtl)));
        cacheConfigs.put("videos", defaultConfig.entryTtl(Duration.ofSeconds(videoUrlTtl)));
        cacheConfigs.put("interactionUrls", defaultConfig.entryTtl(Duration.ofSeconds(interactionUrls)));
        cacheConfigs.put("interactionBlurredUrls", defaultConfig.entryTtl(Duration.ofSeconds(interactionUrls)));
        cacheConfigs.put("thumbnailAvatarUrl", defaultConfig.entryTtl(Duration.ofSeconds(thumbnailAvatarUrlTtl)));
        cacheConfigs.put("globalSoundSettings", defaultConfig.entryTtl(Duration.ofSeconds(globalSoundSettingsTtl)));
        cacheConfigs.put(CHAT_MUTE_INTERVAL, defaultConfig.entryTtl(Duration.ofSeconds(chatMuteIntervalTtl)));
        cacheConfigs.put(USER_GALLERY_URLS, defaultConfig.entryTtl(Duration.ofSeconds(userGalleryUrlsTtl)));
        cacheConfigs.put("verificationPhotoUrl", defaultConfig.entryTtl(Duration.ofSeconds(userGalleryUrlsTtl)));
        cacheConfigs.put("userRights", defaultConfig.entryTtl(Duration.ofMinutes(10)));

        CacheManager cacheManager = RedisCacheManager.builder(jedisConnectionFactory())
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .transactionAware()
                .build();

        log.info("CacheManager создан с JavaTimeModule");
        return cacheManager;
    }

    @Bean
    public RedisTemplate<String, Object> objectRedisTemplate() {

        log.info("Создаю objectRedisTemplate...");

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(jedisConnectionFactory());

        ObjectMapper objectMapper = createObjectMapper();

        GenericJackson2JsonRedisSerializer serializer =
                new GenericJackson2JsonRedisSerializer(objectMapper);

        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        log.info("objectRedisTemplate создан с JavaTimeModule");
        return template;
    }

    private ObjectMapper createObjectMapper() {

        log.info("Создаю ObjectMapper с JavaTimeModule...");

        ObjectMapper objectMapper = new ObjectMapper();

        // Регистрируем модуль для Java 8 date/time
        objectMapper.registerModule(new JavaTimeModule());

        // Отключаем запись дат как timestamp
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Для полиморфной сериализации
        objectMapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );

        log.info("ObjectMapper создан с JavaTimeModule");
        return objectMapper;
    }
}