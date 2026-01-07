package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.exception.email.EmailAlreadyInUseException;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import com.spandev.dating.repository.ReservedUserRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.EmailAvailabilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailAvailabilityServiceImpl implements EmailAvailabilityService {

    private final UserRepository userRepository;

    private final ReservedUserRepository reservedUserRepository;

    private final ChangeEmailRequestRepository emailRequestRepository;

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<Void> emailAvailable(String email) {

        Optional<User> optUser = userRepository.findByEmail(email);
        Optional<ReservedUser> optReservedUser = reservedUserRepository.findByEmail(email);
        Optional<ChangeEmailRequest> optRequest = emailRequestRepository.findFirstNotCompleteByEmail(email);

        if (optUser.isPresent() || optReservedUser.isPresent() || optRequest.isPresent()) {

            throw new EmailAlreadyInUseException("Email уже используется");
        }

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }
}
