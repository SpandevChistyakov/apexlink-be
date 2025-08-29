package com.spandev.dating.service.impl;

import com.spandev.dating.entity.Range;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.RangeRepository;
import com.spandev.dating.service.iface.RangeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RangeServiceImpl implements RangeService {

    private final RangeRepository rangeRepository;

    @Override
    public void saveRange(User user) {

        Range range = mapUserToRange(user);
        rangeRepository.save(range);
    }

    private Range mapUserToRange(User user) {

        log.info("Хочу смапить User To Range");

        Range range =
                new Range()
                        .setUser(user)
                        .setCity(user.getCity())
                        .setGender(user.getGender())
                        .setBirthDate(user.getBirthDate())
                        .setVerified(user.isVerified())
                        .setActive(user.isActive());

        log.info("УСПЕШНО! Все получилось!");

        return range;
    }
}
