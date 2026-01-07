package com.spandev.dating.helper.add_users;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
@RequiredArgsConstructor
public class StatusUtil {

    public String getStatus(int gender, LocalDate birthDate, String city) {

        int years = Period.between(birthDate, LocalDate.now(ZoneId.of("UTC"))).getYears();

        List<String> statusList = getLines(gender, years);
        int randomStatus = ThreadLocalRandom.current().nextInt(0, statusList.size());

        String status = statusList.get(randomStatus);

        if (gender == 2) {

            if (status.contains("{from_years}")) {

                if (years < 30) {

                    int fromYears = years + 5;
                    if (fromYears % 10 == 1) {

                        status = status.replace("{from_years}", fromYears + " года");
                    } else {

                        status = status.replace("{from_years}", fromYears + " лет");
                    }
                } else {

                    if (years % 10 == 1) {

                        status = status.replace("{from_years}", years + " года");
                    } else {

                        status = status.replace("{from_years}", years + " лет");
                    }
                }
            } else if (status.contains("{fr_years}")) {

                if (years < 30) {

                    int to = years + 10;

                    status = status.replace("{fr_years}", String.valueOf(years));

                    if (to % 10 == 1) {

                        status = status.replace("{to_years}", to + " года");
                    } else {

                        status = status.replace("{to_years}", to + " лет");
                    }
                } else {

                    int from = years - 5;
                    int to = years + 5;

                    status = status.replace("{fr_years}", String.valueOf(from));

                    if (to % 10 == 1) {

                        status = status.replace("{to_years}", to + " года");
                    } else {

                        status = status.replace("{to_years}", to + " лет");
                    }
                }
            }
            if (status.contains("{between}")) {

                if (years < 30) {

                    status = status.replace("{between}", years + "-" + (years + 8));
                } else {

                    status = status.replace("{between}", (years - 5) + "-" + (years + 5));
                }
            }
            status = status.replace("{city}", city);
        }

        return status;
    }

    private List<String> getLines(int gender, int years) {

        List<String> lines = new ArrayList<>();

        String fileName = gender == 2 ?
                "/home/spandev/Works/PROJECTS/open25/app/dating/src/main/java/com/spandev/dating/helper/add_users/f_status.txt" :
                "/home/spandev/Works/PROJECTS/open25/app/dating/src/main/java/com/spandev/dating/helper/add_users/m_status.txt";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                int idx = line.indexOf(". ");
                line = line.substring(idx + 2);
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (gender == 2 && years < 35) {

            lines = lines.subList(0, lines.size() - 31);
        }
        if (gender == 1 && years < 40) {

            lines = lines.subList(0, lines.size() - 3);
        }

        return lines;
    }
}
