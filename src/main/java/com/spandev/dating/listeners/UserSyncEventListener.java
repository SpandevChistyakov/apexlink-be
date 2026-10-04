package com.spandev.dating.listeners;

import com.spandev.dating.entity.City;
import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.mapper.GalleryUserMapper;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserSyncEventListener {

    private final ElasticsearchOperations elasticsearchOperations;

    private final UserRepository userRepository;

    private final GalleryUserMapper galleryUserMapper;

    private final CityRepository cityRepository;

    private final UserPhotoRepository photoRepository;

    private final EmailService emailService;

    @Value("${app.founder-id}")
    private long founderId;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserCreated(UserEvents.UserCreatedEvent event) {

        // чтобы я не попадал в ES
        if (event.userId() == founderId) return;

        User user = userRepository.findById(event.userId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + event.userId()));

        arrangeUser(user);

        GalleryUser esUser = mapToGalleryUser(user);
        esUser.setLastActive(Instant.now().getEpochSecond());
        elasticsearchOperations.save(esUser);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserUpdated(UserEvents.UserUpdatedEvent event) {

        // чтобы я не попадал в ES
        if (event.userId() == founderId) return;

        User user = userRepository.findById(event.userId())
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с ID " + event.userId()));

        arrangeUser(user);

        GalleryUser esUser = mapToGalleryUser(user);
        esUser.setLastActive(Instant.now().getEpochSecond());
        elasticsearchOperations.save(esUser);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserDeleted(UserEvents.UserDeletedEvent event) {

        elasticsearchOperations.delete(event.userId().toString(), GalleryUser.class);
    }

    private GalleryUser mapToGalleryUser(User user) {

        log.info("Хочу смапить пользователя в  GalleryUser для хранения в ES");

        GalleryUser esUser = galleryUserMapper.userToGalleryUser(user);

        log.info("УСПЕШНО! Пользователя GalleryUser создал");

        return esUser;
    }

    private void arrangeUser(User user) {

        List<UserPhoto> photoList = photoRepository.getUserPhotos(user.getId());
        List<City> cityList = cityRepository.getUserSecondaryCities(user.getId());
        user.setSecondaryCities(cityList).setUserPhotos(photoList);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleReserveUser(UserEvents.NewUserReserve event) {

        emailService.sendNewUserEmail(event.email(), event.confirmToken(), event.pass());
    }
}
