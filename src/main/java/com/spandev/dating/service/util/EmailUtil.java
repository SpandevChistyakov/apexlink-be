package com.spandev.dating.service.util;

import com.spandev.dating.exception.email.EmailAlreadyInUseException;
import com.spandev.dating.exception.email.InvalidEmailException;
import com.spandev.dating.repository.EmailAvailabilityRepository;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailUtil {

    private final DataValidator dataValidator;

    private final EmailAvailabilityRepository emailAvailabilityRepository;

    private final HmacUtil emailHmacUtil;

    public void validateNewEmail(String newEmail) {

        String emailHash = emailHmacUtil.hmacForEmail(newEmail);
        if (emailAvailabilityRepository.isEmailInUse(emailHash)) {

            throw new EmailAlreadyInUseException("Email уже используется");
        }

        if (!dataValidator.validateEmail(newEmail)) {

            log.error("Невалидный Email");
            throw new InvalidEmailException("Невалидный Email");
        }
    }
}
