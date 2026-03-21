package com.spandev.dating.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.spandev.dating.constant.Constants.NOTIFICATION_EVENTS_TOPIC;
import static com.spandev.dating.constant.Constants.USER_EVENTS_TOPIC;

@Configuration
public class KafkaDevTopicInitializer {

    @Value("${kafka.topics.user-events.partitions:1}")
    private int userEventsPartitions;

    @Value("${kafka.topics.user-events.replication:1}")
    private short userEventsReplication;

    @Value("${kafka.topics.notification-events.partitions:1}")
    private int notificationEventsPartitions;

    @Value("${kafka.topics.notification-events.replication:1}")
    private short notificationEventsReplication;

    @Bean
    public NewTopic userEventsTopic() {

        return new NewTopic(USER_EVENTS_TOPIC, userEventsPartitions, userEventsReplication);
    }

    @Bean
    public NewTopic notificationEventsTopic() {

        return new NewTopic(NOTIFICATION_EVENTS_TOPIC, notificationEventsPartitions, notificationEventsReplication);
    }
}
