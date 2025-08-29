package com.spandev.dating.service.impl;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.UtilService;
import com.spandev.dating.service.iface.PortraitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortraitServiceImpl implements PortraitService {

    private final PortraitMapper portraitMapper;

    private final UtilService utilService;

    private final AutoPortraitRepository portraitRepository;

    @Override
    @Transactional
    public Status updPortrait(Long userId, PortraitDto portraitDto) {

        User user = utilService.fetchUser(userId);

        if (user == null) {

            return Status.USER_NOT_FOUND;
        }

        if (user.getAutoPortrait() == null) {

            AutoPortrait portrait = portraitMapper.dtoToPortrait(portraitDto);
            setPortrait(user, portrait);
        } else {

            portraitMapper.updatePortraitFromDto(portraitDto, user.getAutoPortrait());
        }

        return Status.PORTRAIT_UPDATED;
    }

    private void setPortrait(User user, AutoPortrait portrait) {

        portrait = portraitRepository.save(portrait);
        user.setAutoPortrait(portrait);
    }

}
