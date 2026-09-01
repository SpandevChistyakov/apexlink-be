package com.spandev.dating.securityservice.util;

import com.spandev.dating.entity.ChangePasswordRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.ChangePasswordRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityServiceUtil {

    private final ChangePasswordRequestRepository passwordRequestRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeActiveRequest(User user) {

        ChangePasswordRequest activeRequest = passwordRequestRepository.findByCompletedFalseAndUserUuidId(user.getUuidId());
        if (activeRequest != null) {

            activeRequest
                    .setCompleted(true)
                    .setSuccess(false);
        }
    }
}
