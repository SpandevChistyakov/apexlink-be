package com.spandev.dating.configuration;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.ContainerProperties;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
public class KafkaConfig {

    private static String bootstrapServers;

    private static String defaultConsumerGroupId;

    @Value("${spring.kafka.bootstrap-servers}")
    public void setBootstrapServers(String value) {

        bootstrapServers = value;
    }

    @Value("${spring.kafka.consumer.group-id}")
    public void setDefaultConsumerGroupId(String value) {

        defaultConsumerGroupId = value;
    }

    // ==================== PRODUCERS ====================

    /**
     * PRODUCER: String -> Отправка JSON и текстовых сообщений
     */
    @Configuration
    public static class StringKafkaConfig {

        @Bean
        public ProducerFactory<String, String> stringProducerFactory() {

            Map<String, Object> props = new HashMap<>();
            props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
            props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
            props.put(ProducerConfig.ACKS_CONFIG, "all");
            props.put(ProducerConfig.RETRIES_CONFIG, 3);
            props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "snappy");
            props.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
            props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
            return new DefaultKafkaProducerFactory<>(props);
        }

        @Bean
        public KafkaTemplate<String, String> kafkaStringTemplate() {

            return new KafkaTemplate<>(stringProducerFactory());
        }
    }

    /**
     * PRODUCER: byte[] -> Для бинарных данных, изображений, файлов
     */
    @Configuration
    public static class ByteArrayKafkaConfig {

        @Bean
        public ProducerFactory<String, byte[]> byteArrayProducerFactory() {

            Map<String, Object> props = new HashMap<>();
            props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
            props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);
            props.put(ProducerConfig.ACKS_CONFIG, "all");
            props.put(ProducerConfig.RETRIES_CONFIG, 3);
            props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "snappy");
            props.put(ProducerConfig.BATCH_SIZE_CONFIG, 32768);
            props.put(ProducerConfig.LINGER_MS_CONFIG, 10);
            return new DefaultKafkaProducerFactory<>(props);
        }

        @Bean
        public KafkaTemplate<String, byte[]> kafkaByteArrayTemplate() {

            return new KafkaTemplate<>(byteArrayProducerFactory());
        }
    }

    // ==================== CONSUMERS ====================

    /**
     * CONSUMER: byte[] (основной) - для чтения бинарных данных
     */
    @Configuration
    public static class ByteArrayConsumerConfig {

        @Bean
        public ConsumerFactory<String, byte[]> byteArrayConsumerFactory() {

            Map<String, Object> props = getBaseConsumerProps();
            props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class);
            props.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, 1024);
            props.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, 500);
            props.put(ConsumerConfig.MAX_PARTITION_FETCH_BYTES_CONFIG, 10 * 1024 * 1024);
            return new DefaultKafkaConsumerFactory<>(props);
        }

        @Bean
        public ConcurrentKafkaListenerContainerFactory<String, byte[]> kafkaListenerByteArrayContainerFactory() {

            ConcurrentKafkaListenerContainerFactory<String, byte[]> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();
            factory.setConsumerFactory(byteArrayConsumerFactory());
            factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
            factory.setConcurrency(3);
            return factory;
        }

        @Bean
        public ConcurrentKafkaListenerContainerFactory<String, byte[]> batchKafkaListenerContainerFactory() {

            ConcurrentKafkaListenerContainerFactory<String, byte[]> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();
            factory.setConsumerFactory(byteArrayConsumerFactory());
            factory.setBatchListener(true);
            factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);
            factory.setConcurrency(2);
            return factory;
        }
    }

    /**
     * CONSUMER: String - для чтения JSON и текста
     */
    @Configuration
    public static class StringConsumerConfig {

        @Bean
        public ConsumerFactory<String, String> stringConsumerFactory() {

            Map<String, Object> props = getBaseConsumerProps();
            props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
            return new DefaultKafkaConsumerFactory<>(props);
        }

        @Bean
        public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerStringContainerFactory() {

            ConcurrentKafkaListenerContainerFactory<String, String> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();
            factory.setConsumerFactory(stringConsumerFactory());
            factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
            factory.setConcurrency(3);
            return factory;
        }

        @Bean
        public ConcurrentKafkaListenerContainerFactory<String, String> batchStringKafkaListenerContainerFactory() {

            ConcurrentKafkaListenerContainerFactory<String, String> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();
            factory.setConsumerFactory(stringConsumerFactory());
            factory.setBatchListener(true);
            factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);
            factory.setConcurrency(2);
            return factory;
        }
    }

    // ==================== ОБЩИЕ НАСТРОЙКИ ====================

    /**
     * Базовые настройки потребителя (общие для всех типов)
     */
    private static Map<String, Object> getBaseConsumerProps() {

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, defaultConsumerGroupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 500);
        props.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 3000);
        props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, 45000);
        return props;
    }
}