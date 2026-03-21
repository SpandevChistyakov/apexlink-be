package com.spandev.dating.service.impl;

import com.spandev.dating.entity.ProfileView;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.ProfileViewRepository;
import com.spandev.dating.service.iface.ProfileViewService;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import com.spandev.dating.service.kafka.mapper.ViewProfileUserMapper;
import com.spandev.dating.ws.impl.WebSocketNotificationServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileViewServiceImpl implements ProfileViewService {

    private final ProfileViewRepository viewRepository;

    private final ViewProfileUserMapper userMapper;

    /**
     * <p>
     * В таблице сохраняется каждый просмотр профиля пользователя,
     * кроме просмтра своего профиля
     * </p>
     * <p>
     * Из таблицы извлекаются данные о НЕПРОСМОТРЕННЫХ посещениях
     * профиля (поле checked=false) по полям viewer/profileOwner. Если
     * такие записи есть, то они переводятся в статус "checked=true"
     * и уведомление владельцу профиля НЕ отправляется. Если таких
     * записей нет, то отправляется уведомление о новом просмтре
     * </p>
     * <p>
     * В любом случае добавляется запись со статусом "checked=false"
     * </p>
     *
     * @see WebSocketNotificationServiceImpl#sendProfileViewNotification
     */
    @Override
    @Transactional
    public boolean saveProfileView(ViewProfileNotificationDto viewProfileDto) {

        if (viewProfileDto.getProfileOwnerUuid().equals(viewProfileDto.getViewerUuid())) {
            log.debug("Просмотр своего профиля. UUID пользователя: {}", viewProfileDto.getProfileOwnerUuid());
            return false;
        }

        boolean notificationRequired = true;

        Long viewerId = viewProfileDto.getViewerId();
        Long profileOwnerId = viewProfileDto.getProfileOwnerId();
        List<ProfileView> viewsList = viewRepository.findUncheckedByViewerAndViewed(viewerId, profileOwnerId);

        User viewer = userMapper.toViewer(viewProfileDto);
        User profileOwner = userMapper.toProfileOwner(viewProfileDto);

        if (!viewsList.isEmpty()) {

            // по логике в списке всегда и будет только один элемент
            // потому что если из базы возвращается просмотр с checked=false
            // то здесь он искусственно переводится в статус checked=true
            // и добавляется новая запись с checked=false просмотром
            ProfileView view = viewsList.get(0);
            view.setChecked(true);

            notificationRequired = false;
        }

        log.info("Сохраняю новый просмотр профиля. UUID гостя: {}, UUID владельца профиля: {}",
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
}
