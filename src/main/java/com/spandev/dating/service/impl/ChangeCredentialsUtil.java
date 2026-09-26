package com.spandev.dating.service.impl;

import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.enums.EmailHolderType;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import com.spandev.dating.repository.EmailRegistryRepository;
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

    private final EmailRegistryRepository emailRegistryRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAttemptsCnt(Long requestId) {

        ChangeEmailRequest managed = emailRequestRepository.findById(requestId).orElseThrow();

        if (managed.isCompleted()) return;

        managed.setAttemptsCnt(managed.getAttemptsCnt() + 1);

        if (managed.getAttemptsCnt() == 3) {

            managed
                    .setCompleted(true)
                    .setSuccess(false);

            emailRegistryRepository
                    .release(managed.getNewEmailHash(), EmailHolderType.CHANGE_REQUEST.getId());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void releaseEmail(Long requestId, int attemptsCnt) {

        ChangeEmailRequest managed = emailRequestRepository.findById(requestId).orElseThrow();

        managed
                .setAttemptsCnt(attemptsCnt)
                .setCompleted(true)
                .setSuccess(false);
        emailRegistryRepository
                .release(managed.getNewEmailHash(), EmailHolderType.CHANGE_REQUEST.getId());
    }

}
