package com.spandev.dating.helper.add_users;

import com.spandev.dating.entity.City;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SaveUsers {

    private final UserRepository userRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final CityRepository cityRepository;

    @Transactional
    public void saveUser(User u) {

        User user = saveU(u);
//        List<City> cityList = cityRepository.
        applicationEventPublisher.publishEvent(new UserEvents.UserCreatedEvent(user.getId()));
    }

    private User saveU(User u){
        return userRepository.save(u);
    }

}
