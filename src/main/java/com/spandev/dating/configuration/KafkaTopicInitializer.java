package com.spandev.dating.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.spandev.dating.constant.Constants.*;

@Configuration
public class KafkaTopicInitializer {

    @Value("${kafka.topics.user-events.partitions:1}")
    private int userEventsPartitions;

    @Value("${kafka.topics.user-events.replication:1}")
    private short userEventsReplication;

    @Value("${kafka.topics.notification-events.partitions:1}")
    private int notificationEventsPartitions;

    @Value("${kafka.topics.notification-events.replication:1}")
    private short notificationEventsReplication;

    @Value("${kafka.topics.chat-message-events.partitions:1}")
    private int chatMessageEventsPartitions;

    @Value("${kafka.topics.chat-message-events.replication:1}")
    private short chatMessageEventsReplication;

    @Value("${kafka.topics.photo-events.partitions:1}")
    private int photoEventsPartitions;

    @Value("${kafka.topics.photo-events.replication:1}")
    private short photoEventsReplication;

    @Bean
    public NewTopic userEventsTopic() {

        return new NewTopic(USER_EVENTS_TOPIC, userEventsPartitions, userEventsReplication);
    }

    @Bean
    public NewTopic notificationEventsTopic() {

        return new NewTopic(NOTIFICATION_EVENTS_TOPIC, notificationEventsPartitions, notificationEventsReplication);
    }

    @Bean
    public NewTopic chatMessageEventsTopic() {

        return new NewTopic(CHAT_MESSAGE_EVENTS_TOPIC, chatMessageEventsPartitions, chatMessageEventsReplication);
    }

    @Bean
    public NewTopic photoEventsTopic() {
        return new NewTopic(PHOTO_EVENTS_TOPIC, photoEventsPartitions, photoEventsReplication);
    }
}