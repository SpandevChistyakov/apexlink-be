package com.spandev.dating.helper.add_users;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
@RequiredArgsConstructor
public class BirthDateUtil {

    public LocalDate getBirthDate() {

        int y = getYear();

        Random rnd = new Random();
        int m = rnd.nextInt(12) + 1;

        int d = getDate(m);

        return LocalDate.of(y, m, d);
    }

    private int getYear() {

        Random rnd = new Random();
        int pnt = rnd.nextInt(100) + 1;
        int min = 1960, max = 2006;

        if (pnt < 8) {
            max = 1965;
        } else if (pnt < 18) {
            min = 1966;
            max = 1975;
        } else if (pnt < 38) {
            min = 1976;
            max = 1985;
        } else if (pnt < 68) {
            min = 1986;
            max = 1995;
        } else if (pnt < 88) {
            min = 1996;
            max = 2003;
        } else {
            min = 2004;
        }

        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    private int getDate(int m) {

        if (m == 2) {
            return ThreadLocalRandom.current().nextInt(1, 28 + 1);
        } else if (m == 4 || m == 6 || m == 9 || m == 11) {
            return ThreadLocalRandom.current().nextInt(1, 30 + 1);
        }
        return ThreadLocalRandom.current().nextInt(1, 31 + 1);
    }
}
