package com.spandev.dating.ws.iface;

import com.spandev.dating.dto.user.VerificationStatusDto;
import com.spandev.dating.events.UpdatePhotoVerificationStatusEvent;
import com.spandev.dating.events.UserContentOperationEvent;
import com.spandev.dating.events.UserVerifiedEvent;
import com.spandev.dating.events.VideoModeratedEvent;

import java.util.UUID;

public interface UserUtilNotificationService {

    void sendVerifiedStatus(UUID userUuid, Boolean verified);

    void sendVideoModerationResult(VideoModeratedEvent event);

    void sendUserVerifiedEvent(UserVerifiedEvent event);

    void sendUserContentOperation(UserContentOperationEvent event);

    void sendUpdatePhotoVerificationStatusEvent(UpdatePhotoVerificationStatusEvent event);

    void sendUpdateVerificationDataEvent(VerificationStatusDto dto);
}
