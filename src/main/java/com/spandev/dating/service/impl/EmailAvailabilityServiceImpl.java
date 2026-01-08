package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.exception.email.EmailAlreadyInUseException;
import com.spandev.dating.repository.EmailAvailabilityRepository;
import com.spandev.dating.service.EmailCrypto;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.EmailAvailabilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailAvailabilityServiceImpl implements EmailAvailabilityService {

    private final EmailAvailabilityRepository emailAvailabilityRepository;

    private final EmailCrypto emailCrypto;

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<Void> emailAvailable(String email) {

        String emailHash = emailCrypto.hmac(email);
        if (emailAvailabilityRepository.isEmailInUse(emailHash)) {

            throw new EmailAlreadyInUseException("Email уже используется");
        }

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }
}
