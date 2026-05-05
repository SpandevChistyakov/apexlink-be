package com.spandev.dating.service.util;

import com.spandev.dating.exception.email.EmailAlreadyInUseException;
import com.spandev.dating.exception.email.InvalidEmailException;
import com.spandev.dating.repository.EmailAvailabilityRepository;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordUtil {

    public String genPass() {

        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "!@#$%^&*";
        String allChars = upper + lower + digits + special;

        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        // Гарантируем минимум по одному символу каждого типа
        password.append(upper.charAt(random.nextInt(upper.length())));
        password.append(lower.charAt(random.nextInt(lower.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(special.charAt(random.nextInt(special.length())));

        // Добиваем до нужной длины
        for (int i = 4; i < 12; i++) { // 12 символов total
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // Перемешиваем символы
        return shuffleString(password.toString(), random);
    }

    private String shuffleString(String input, SecureRandom random) {

        char[] chars = input.toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }
}
