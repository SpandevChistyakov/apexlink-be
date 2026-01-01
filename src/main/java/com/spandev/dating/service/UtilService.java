package com.spandev.dating.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class UtilService {

    private static final Pattern ALLOWED_CHARACTERS_PATTERN =
            Pattern.compile("[^\\p{L}\\p{N}\\p{P}\\p{S}\\x20-\\x7E]",
                    Pattern.UNICODE_CHARACTER_CLASS);

    public static final int MAX_FIELD_LENGTH = 1000;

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
