package com.spandev.dating.listeners;

import com.spandev.dating.entity.PhotoDescriptionModeration;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.events.UrlUpdateNeededEvent;
import com.spandev.dating.repository.PhotoDescriptionModerationRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.ws.iface.UrlUpdateNeededNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class UrlUpdateNeededListener {

    private final UserPhotoRepository photoRepository;

    private final PhotoDescriptionModerationRepository descriptionModerationRepository;

    private final UrlUpdateNeededNotificationService notificationService;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUrlUpdateNeededEvent(UrlUpdateNeededEvent event) {

        User user = null;
        if (event.getDescriptionModerationId() != null) {

            long descId = event.getDescriptionModerationId();
            PhotoDescriptionModeration moderation =
                    descriptionModerationRepository.findByIdWithUserPhotoAndUser(descId).orElseThrow();
            user = moderation.getUserPhoto().getUser();
        } else if (event.getPhotoId() != null) {

            long photoId = event.getPhotoId();
            UserPhoto photo = photoRepository.findByIdWithUser(photoId).orElseThrow();
            user = photo.getUser();
        }

        notificationService.sendNewUrls(user);
    }
}
