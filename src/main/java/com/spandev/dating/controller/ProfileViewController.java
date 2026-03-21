package com.spandev.dating.controller;

import com.spandev.dating.entity.User;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.KafkaMessage;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import com.spandev.dating.service.kafka.producer.KafkaProducerService;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.spandev.dating.constant.Constants.NOTIFICATION_EVENTS_TOPIC;
import static com.spandev.dating.constant.Constants.PROFILE_VIEW_EVENT;

@Slf4j
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileViewController {

    private final UserRepository userRepository;

    private final KafkaProducerService producerService;

    private final MapperUtil mapperUtil;

    /**
     * Эндпоинт для обработки просмотра профиля и отправки
     * уведомления владельцу профиля
     */
    @PostMapping("/{profileOwnerUuid}/view")
    public ResponseEntity<?> viewProfile(@AuthenticationPrincipal User currentUser, @PathVariable UUID profileOwnerUuid) {

        try {

            User profileOwner = userRepository.findByUuidId(profileOwnerUuid).orElseThrow(UserNotFoundException::new);

            ViewProfileNotificationDto dto = new ViewProfileNotificationDto()
                    .setViewerUuid(currentUser.getUuidId())
                    .setViewerId(currentUser.getId())
                    .setProfileOwnerUuid(profileOwner.getUuidId())
                    .setProfileOwnerId(profileOwner.getId());

            String notification = mapperUtil.objToJsonString(dto);
            KafkaMessage notificationMessage = new KafkaMessage()
                    .setEvent(PROFILE_VIEW_EVENT)
                    .setMessage(notification);

            producerService.sendObjectAsJson(NOTIFICATION_EVENTS_TOPIC, notificationMessage);

            return ResponseEntity.ok().build();

        } catch (Exception e) {

            log.error("ОШИБКА! {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
