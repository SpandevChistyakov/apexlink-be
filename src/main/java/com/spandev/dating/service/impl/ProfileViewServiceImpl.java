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
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileViewServiceImpl implements ProfileViewService {

    private final ProfileViewRepository viewRepository;

    /**
     * <p>
     * В таблице установлен составной constraint UNIQUE по полям viewer/viewed.
     * Если такая запись уже есть, то просто обновляется время просмотра и
     * снимается флаг checked (владелец профиля увидел гостя. Возможно он и есть false).
     * Метод возвращает флаг - нужно ли отправлять уведомление о просмотре
     * владельцу профиля.
     * Если записи нет или если владелец уже увидел гостя (если запись есть),
     * то уведомление нужно.
     * Если запись есть и при этом владелец профиля еще не увидел гостя, то
     * уведомление отправлять не надо. Просто обновляется время просмотра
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

        Optional<ProfileView> optView = viewRepository.findByViewerAndViewed(viewer, profileOwner);

        if (optView.isPresent()) {

            ProfileView view = optView.get();
            notificationRequired = view.isChecked();

            view
                    .setChecked(false)
                    .setViewedAt(Instant.now());
        } else {
            viewRepository.save(
                    new ProfileView()
                            .setViewer(viewer)
                            .setViewed(profileOwner)
                            .setViewedAt(Instant.now())
                            .setChecked(false)
            );
        }

        return notificationRequired;
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getUncheckedViewCnt(Long userId) {

        return viewRepository.findAllUncheckedByUser(userId);
    }
}
