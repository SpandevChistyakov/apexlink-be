package com.spandev.dating.service;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UuidCtl;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.UuidCtlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class UtilService {

    private final UserRepository userRepository;

    private final UuidCtlRepository uuidCtlRepository;

    private static final Pattern ALLOWED_CHARACTERS_PATTERN =
            Pattern.compile("[^\\p{L}\\p{N}\\p{P}\\p{S}\\x20-\\x7E]",
                    Pattern.UNICODE_CHARACTER_CLASS);

    public static final int MAX_FIELD_LENGTH = 1000;

    public UUID getUuid() {

        UUID uuid = null;

        boolean uuidExists = true;

        while (uuidExists) {

            uuid = UUID.randomUUID();
            Optional<UuidCtl> uuidCtl = uuidCtlRepository.findByUuid(uuid);

            if (uuidCtl.isEmpty()) {

                UuidCtl el = new UuidCtl().setUuid(uuid);
                uuidCtlRepository.save(el);

                uuidExists = false;
            }
        }

        return uuid;
    }

    public User fetchUser(Long userId) {

        Optional<User> mbUser = userRepository.findById(userId);

        return mbUser.orElse(null);
    }

    public String sanitizeProfileFieldText(String text) {

        if (text == null) {

            return "";
        }

        text = text.trim();

        if (!text.isEmpty()) {

            text = ALLOWED_CHARACTERS_PATTERN.matcher(text).replaceAll("");
        }

        if (text.length() > MAX_FIELD_LENGTH) {

            text = text.substring(0, 1000);
        }

        return text;
    }
}
