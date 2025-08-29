package com.spandev.dating.service.impl;

import com.spandev.dating.dto.gift.PresentGiftDto;
import com.spandev.dating.entity.Gift;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.GiftRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.GiftService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class GiftServiceImpl implements GiftService {

    private final UserRepository userRepository;

    private final GiftRepository giftRepository;

    @Override
    public List<Gift> getUserGifts(Long userId) {

        log.info("Хочу получить список подарков пользователя ID: {}", userId);

        User user = fetchUser(userId);

        if (user == null) {

            log.error("ОШИБКА! user == null, Возвращаю пустой список");
            return Collections.emptyList();
        }

        log.info("Иду в базу за подарками");

        List<Gift> userGifts = giftRepository.findByToUser(user);

        log.info("УСПЕШНО! Подарки получил. Количество: {}", userGifts.size());

        return userGifts;
    }

    @Override
    @Transactional
    public Status presentGift(PresentGiftDto dto, String currentUserLogin) {

        Optional<User> mbToUser = userRepository.findById(dto.getToUser());
        Optional<User> mbFromUser = userRepository.findById(dto.getFromUser());

        if (mbToUser.isEmpty() || mbFromUser.isEmpty()) return Status.USER_NOT_FOUND;

        Gift gift = buildGift(mbToUser.get(), mbFromUser.get(), dto);

        giftRepository.save(gift);

        return Status.SUCCESS;
    }

    private Gift buildGift(User toUser, User fromUser, PresentGiftDto dto) {

        log.info("Хочу создать Gift для пользователя {} от пользователя {}", toUser, fromUser);

        Gift gift =
                new Gift()
                        .setToUser(toUser)
                        .setFromUser(fromUser)
                        .setGiftId(dto.getGiftId())
                        .setMessage(dto.getMessage())
                        .setPrivateGift(dto.isPrivateGift())
                        .setAnonym(dto.isAnonym())
                        .setMsgSeen(dto.isMsgSeen())
                        .setAnonymToAll(dto.isAnonymToAll())
                        .setGiftedAt(LocalDateTime.now());

        log.info("УСПЕШНО! Gift создан");

        return gift;
    }

    private User fetchUser(Long userId) {

        Optional<User> mbUser = userRepository.findById(userId);

        return mbUser.orElse(null);
    }
}
