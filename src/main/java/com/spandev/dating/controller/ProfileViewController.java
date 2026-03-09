package com.spandev.dating.controller;

import com.spandev.dating.entity.User;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import com.spandev.dating.service.kafka.producer.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.spandev.dating.constant.Constants.NOTIFICATION_TOPIC;

@Slf4j
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileViewController {

    private final UserRepository userRepository;

    private final KafkaProducerService producerService;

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

            producerService.sendObjectAsJson(NOTIFICATION_TOPIC, dto);

            return ResponseEntity.ok().build();

        } catch (Exception e) {

            log.error("Error viewing profile: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
