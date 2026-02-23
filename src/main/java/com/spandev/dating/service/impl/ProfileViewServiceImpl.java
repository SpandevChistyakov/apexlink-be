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
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileViewServiceImpl implements ProfileViewService {

    private final ProfileViewRepository viewRepository;

    @Override
    @Transactional
    public void saveProfileView(User profileOwner, User viewer) {

        viewRepository.save(
                new ProfileView()
                        .setViewer(viewer)
                        .setViewed(profileOwner)
                        .setViewedAt(Instant.now())
                        .setChecked(false)
        );
    }

    @Override
    public Integer getUncheckedViewCnt(UUID userUuid) {

        return viewRepository.findAllUncheckedByUser(userUuid);
    }
}
