package com.spandev.dating.service.impl;

import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.ProfileView;
import com.spandev.dating.entity.User;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.KafkaMessage;
import com.spandev.dating.repository.ProfileViewRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.BlackListService;
import com.spandev.dating.service.iface.ProfileViewService;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import com.spandev.dating.service.kafka.producer.KafkaProducerService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.MapperUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.ws.impl.WebSocketNotificationServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.NOTIFICATION_EVENTS_TOPIC;
import static com.spandev.dating.constant.Constants.PROFILE_VIEW_EVENT;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileViewServiceImpl implements ProfileViewService {

    private final ProfileViewRepository viewRepository;

    private final UserRepository userRepository;

    private final KafkaProducerService producerService;

    private final BlackListService blackListService;

    private final MapperUtil mapperUtil;

    private final CacheUtil cacheUtil;

    /**
     * Saves a profile view and determines whether a notification should be sent.
     *
     * <p>This method is called when one user views another user's profile.
     * It manages the notification logic to avoid spamming the profile owner.</p>
     *
     * <p>Notification rules:
     * If there is an existing unchecked view (checked=false) from the same viewer to the same profile owner,
     * that record is marked as checked=true, and a new unchecked view is added.
     * In this case, no notification is sent because the viewer is already "known".
     * If no unchecked view exists, a new unchecked view is added and a notification is sent.</p>
     *
     * <p>In both cases, a new view record with checked=false is always added.</p>
     *
     * @param viewProfileDto DTO containing viewer and profile owner information
     * @return true if a notification should be sent, false otherwise
     * @see WebSocketNotificationServiceImpl#sendProfileViewNotification
     */
    @Override
    @Transactional
    public boolean saveProfileView(ViewProfileNotificationDto viewProfileDto) {

        if (viewProfileDto.getProfileOwnerUuid().equals(viewProfileDto.getViewerUuid())) {
            log.debug("Attempted to view own profile. Profile owner UUID: {}", viewProfileDto.getProfileOwnerUuid());
            return false;
        }

        boolean notificationRequired = true;

        Long viewerId = viewProfileDto.getViewerId();
        Long profileOwnerId = viewProfileDto.getProfileOwnerId();

        // Блокировка на viewer
        User viewer = userRepository.findByIdForUpdate(viewerId)
                .orElseThrow(UserNotFoundException::new);
        User profileOwner = userRepository.findById(profileOwnerId)
                .orElseThrow(UserNotFoundException::new);

        List<ProfileView> viewsList = viewRepository.findUncheckedByViewerAndViewed(viewerId, profileOwnerId);

        // когда будешь удалять, не забудь удалить маппер
//        User viewer = userMapper.toViewer(viewProfileDto);
//        User profileOwner = userMapper.toProfileOwner(viewProfileDto);

        if (!viewsList.isEmpty()) {
            // By logic, there will always be only one element in the list.
            // Because if the database returns a view with checked=false,
            // it is artificially set to checked=true here,
            // and a new view record with checked=false is added.
            ProfileView view = viewsList.getFirst();
            view.setChecked(true);

            notificationRequired = false;
        }

        log.info("Saving profile view. Viewer UUID: {}, Profile owner UUID: {}",
                viewProfileDto.getViewerUuid(), viewProfileDto.getProfileOwnerUuid());
        viewRepository.save(
                new ProfileView()
                        .setViewer(viewer)
                        .setViewed(profileOwner)
                        .setViewedAt(Instant.now())
                        .setChecked(false)
        );

        return notificationRequired;
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getUncheckedViewCnt(Long userId) {

        return viewRepository.findNewViewsCnt(userId);
    }

    @Override
    @Transactional
    public ServerResponse<Void> handleNewView(User currentUser, UUID profileOwnerUuid) {

        BlackLIstDto blackLIstDto = blackListService.isInBlackList(currentUser, profileOwnerUuid);
        if (blackLIstDto.isHeBlockedMe()) {

            return new ServerResponse<Void>().setStatus(Status.SUCCESS);
        }

        if (!currentUser.getUuidId().equals(profileOwnerUuid)) {

            cacheUtil.clearUserViewCache(profileOwnerUuid);
        }

        KafkaMessage notificationMessage = buildViewNotificationMessage(currentUser, profileOwnerUuid);
        producerService.sendObjectAsJson(NOTIFICATION_EVENTS_TOPIC, notificationMessage);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    private KafkaMessage buildViewNotificationMessage(User currentUser, UUID profileOwnerUuid) {

        User profileOwner = userRepository.findByUuidId(profileOwnerUuid)
                .orElseThrow(UserNotFoundException::new);

        ViewProfileNotificationDto dto = new ViewProfileNotificationDto()
                .setViewerUuid(currentUser.getUuidId())
                .setViewerId(currentUser.getId())
                .setProfileOwnerUuid(profileOwner.getUuidId())
                .setProfileOwnerId(profileOwner.getId());

        String notification = mapperUtil.objToJsonString(dto);
        return new KafkaMessage()
                .setEvent(PROFILE_VIEW_EVENT)
                .setMessage(notification);
    }
}