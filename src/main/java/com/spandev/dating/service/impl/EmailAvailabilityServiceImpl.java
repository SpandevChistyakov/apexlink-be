package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.exception.email.EmailAlreadyInUseException;
import com.spandev.dating.exception.email.InvalidEmailException;
import com.spandev.dating.repository.EmailAvailabilityRepository;
import com.spandev.dating.service.iface.EmailAvailabilityService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailAvailabilityServiceImpl implements EmailAvailabilityService {

    private final EmailAvailabilityRepository emailAvailabilityRepository;

    private final DataValidator validator;

    private final HmacUtil emailHmacUtil;

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<Void> emailAvailable(String email) {

        checkEmailValid(email);
        checkEmailInUse(email);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    private void checkEmailValid(String email) {

        if (!validator.validateEmail(email)) {
            throw new InvalidEmailException("Некорректный формат email");
        }
    }

    private void checkEmailInUse(String email) {

        String emailHash = emailHmacUtil.hmacForEmail(email);
        if (emailAvailabilityRepository.isEmailInUse(emailHash)) {
            throw new EmailAlreadyInUseException("Email уже используется");
        }
    }
}
