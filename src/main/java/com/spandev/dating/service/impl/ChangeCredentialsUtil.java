package com.spandev.dating.service.impl;

import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangeCredentialsUtil {

    private final ChangeEmailRequestRepository emailRequestRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAttemptsCnt(ChangeEmailRequest request) {

        request.setAttemptsCnt(request.getAttemptsCnt() + 1);

        if (request.getAttemptsCnt() == 3) {
            request
                    .setCompleted(true)
                    .setSuccess(false);
        }

        emailRequestRepository.save(request);
    }

}
