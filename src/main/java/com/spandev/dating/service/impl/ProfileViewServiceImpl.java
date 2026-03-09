package com.spandev.dating.service.impl;

import com.spandev.dating.entity.ProfileView;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.ProfileViewRepository;
import com.spandev.dating.service.iface.ProfileViewService;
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

    /**
     * <p>
     * В таблице сохраняется каждый просмотр профиля пользователя,
     * кроме просмтра своего профиля
     * </p>
     * <p>
     * Из таблицы извлекаются данные о НЕПРОСМОТРЕННЫХ посещениях
     * профиля (поле checked) по полям viewer/profileOwner. Если
     * такие записи есть, то они переводятся в статус "checked=true"
     * и уведомление владельцу профиля НЕ отправляется. Если таких
     * записей нет, то отправляется уведомление о новом просмтре
     * </p>
     * <p>
     * В любом случае добавляется запись со статусом "checked=false"
     * </p>
     *
     * @see com.spandev.dating.service.impl.WebSocketNotificationServiceImpl#sendProfileViewNotification
     */
    @Override
    @Transactional
    public boolean saveProfileView(User profileOwner, User viewer) {

        if (profileOwner.getUuidId().equals(viewer.getUuidId())) {
            log.debug("Просмотр своего профиля. UUID пользователя: {}", profileOwner.getUuidId());
            return false;
        }

        boolean notificationRequired = true;

        List<ProfileView> viewsList = viewRepository.findUncheckedByViewerAndViewed(viewer.getId(), profileOwner.getId());

        if (!viewsList.isEmpty()) {

            // по логике в списке всегда и будет только один элемент
            // потому что если из базы возвращается нечекнутый просмотр
            // то здесь он искусственно переводится в статус "просмотрен"
            // и добавляется новая запись с уже нечекнутым просмотром
            ProfileView view = viewsList.get(0);
            view.setChecked(true);

            notificationRequired = false;
        }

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
