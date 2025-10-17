package com.spandev.dating.helper.add_users;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
@RequiredArgsConstructor
public class NameUtil {

    public String getName(String gender) {

        Random rnd = new Random();
        int n = rnd.nextInt(100) + 1;

        if (gender.equals("f")) {

            return getFName(n);
        } else {

            return getMName(n);
        }
    }

    private String getFName(int n) {

        int min = 0, max = 0, r = 0;

        if (n < 16) {
            max = 4;
        } else if (n < 31) {
            min = 5;
            max = 15;
        } else if (n < 44) {
            min = 16;
            max = 30;
        } else if (n < 55) {
            min = 31;
            max = 46;
        } else if (n < 61) {
            min = 47;
            max = 64;
        } else if (n < 68) {
            min = 65;
            max = 80;
        } else if (n < 76) {
            min = 81;
            max = 95;
        } else if (n < 85) {
            min = 96;
            max = 114;
        } else if (n < 92) {
            min = 115;
            max = 126;
        } else if (n < 97) {
            min = 127;
            max = 168;
        } else {
            min = 169;
            max = 184;
        }

        r = ThreadLocalRandom.current().nextInt(min, max + 1);

        return getFnameList().get(r);
    }

    private String getMName(int n) {

        int min = 0, max = 0, r = 0;

        if (n < 26) {
            max = 5;
        } else if (n < 41) {
            min = 6;
            max = 13;
        } else if (n < 56) {
            min = 14;
            max = 21;
        } else if (n < 71) {
            min = 22;
            max = 26;
        } else if (n < 86) {
            min = 27;
            max = 39;
        } else if (n < 97) {
            min = 40;
            max = 55;
        } else {
            min = 56;
            max = 69;
        }

        r = ThreadLocalRandom.current().nextInt(min, max + 1);

        return getMnameList().get(r);
    }

    private List<String> getMnameList() {

        List<String> res = new ArrayList<>();

        // 0 - 5 // 1 - 25 %
        res.add("Александр");
        res.add("Андрей");
        res.add("Алексей");
        res.add("Сергей");
        res.add("Владимир");
        res.add("Дмитрий");

        // 6 - 13 // 26 - 40 %
        res.add("Виталий");
        res.add("Павел");
        res.add("Виктор");
        res.add("Максим");
        res.add("Михаил");
        res.add("Константин");
        res.add("Иван");
        res.add("Юрий");

        // 14 - 21 // 41 - 55 %
        res.add("Евгений");
        res.add("Олег");
        res.add("Василий");
        res.add("Игорь");
        res.add("Кирилл");
        res.add("Антон");
        res.add("Роман");
        res.add("Денис");

        // 22 - 26 // 56 - 70 %
        res.add("Артем");
        res.add("Борис");
        res.add("Илья");
        res.add("Вадим");
        res.add("Артур");

        // 27 - 39 // 71 - 85 %
        res.add("Анатолий");
        res.add("Вячеслав");
        res.add("Валерий");
        res.add("Владислав");
        res.add("Валентин");
        res.add("Николай");
        res.add("Глеб");
        res.add("Никита");
        res.add("Станислав");
        res.add("Леонид");
        res.add("Арсений");
        res.add("Георгий");
        res.add("Геннадий");

        // 40 - 55 // 86 - 96 %
        res.add("Аркадий");
        res.add("Фёдор");
        res.add("Семён");
        res.add("Григорий");
        res.add("Даниил");
        res.add("Пётр");
        res.add("Егор");
        res.add("Лев");
        res.add("Герман");
        res.add("Макар");
        res.add("Матвей");
        res.add("Ренат");
        res.add("Родион");
        res.add("Степан");
        res.add("Филипп");
        res.add("Эдуард");

        // 56 - 69 // 97 - 100 %
        res.add("Аким");
        res.add("Юлий");
        res.add("Марк");
        res.add("Яков");
        res.add("Тарас");
        res.add("Захар");
        res.add("Ролан");
        res.add("Ян");
        res.add("Эрик");
        res.add("Роберт");
        res.add("Жан");
        res.add("Рафаэль");
        res.add("Марсель");
        res.add("Камиль");

        return res;
    }

    private List<String> getFnameList() {

        List<String> res = new ArrayList<>();

        // 0 - 4 // 1 - 15 %
        res.add("Анна");
        res.add("Анастасия");
        res.add("Екатерина");
        res.add("Елена");
        res.add("Мария");

        // 5 - 15 // 16 - 30 %
        res.add("Светлана");
        res.add("Валентина");
        res.add("Александра");
        res.add("Алёна");
        res.add("Ирина");
        res.add("Надежда");
        res.add("Дарья");
        res.add("Наталья");
        res.add("Юлия");
        res.add("Виктория");
        res.add("Марина");

        // 16 - 30 // 31 - 43 %
        res.add("Любовь");
        res.add("Вероника");
        res.add("Евгения");
        res.add("Алиса");
        res.add("Галина");
        res.add("Алла");
        res.add("Яна");
        res.add("Алина");
        res.add("Лариса");
        res.add("Ольга");
        res.add("Вера");
        res.add("Людмила");
        res.add("Оксана");
        res.add("Татьяна");
        res.add("Олеся");

        // 31 - 46 // 44 - 54 %
        res.add("Инна");
        res.add("Полина");
        res.add("Ангелина");
        res.add("Анжелика");
        res.add("Ксения");
        res.add("Анита");
        res.add("Кристина");
        res.add("Елизавета");
        res.add("Валерия");
        res.add("Лидия");
        res.add("Леся");
        res.add("Антонина");
        res.add("Нина");
        res.add("Арина");
        res.add("Диана");
        res.add("Зинаида");

        // 47 - 64 // 55 - 60 %
        res.add("Кира");
        res.add("Инга");
        res.add("Ирма");
        res.add("Аксинья");
        res.add("Анжела");
        res.add("Карина");
        res.add("Амалия");
        res.add("Ася");
        res.add("Василиса");
        res.add("Варвара");
        res.add("Ева");
        res.add("Снежана");
        res.add("Жанна");
        res.add("Лара");
        res.add("Лаура");
        res.add("Маргарита");
        res.add("Лера");
        res.add("Нелли"); // Эля

        // 65 - 80 // 61 - 67 %
        res.add("Василина");
        res.add("Дана");
        res.add("Злата");
        res.add("Лика");
        res.add("Лиана");
        res.add("Лилия");
        res.add("Линда");
        res.add("Лия");
        res.add("Лора");
        res.add("Лана");
        res.add("Лилиана");
        res.add("Лина");
        res.add("Луиза");
        res.add("Марианна");
        res.add("Лада");
        res.add("Мила");

        // 81 - 95 // 68 - 75 %
        res.add("Ассоль");
        res.add("Аэлита");
        res.add("Агата");
        res.add("Адриана");
        res.add("Дарина");
        res.add("Андриана");
        res.add("Влада");
        res.add("Адель");
        res.add("Зоя");
        res.add("Инесса");
        res.add("Камилла");
        res.add("Каролина");
        res.add("Клара");
        res.add("Лолита");
        res.add("Майя");

        // 96 - 114 // 76 - 84 %
        res.add("Нинель");
        res.add("Нана");
        res.add("Ника");
        res.add("Нона");
        res.add("Регина");
        res.add("Рита");
        res.add("Роксана");
        res.add("Раиса");
        res.add("Рената");
        res.add("Римма");
        res.add("Роза");
        res.add("Руслана");
        res.add("Сабрина");
        res.add("Слава");
        res.add("София");
        res.add("Стелла");
        res.add("Соня");
        res.add("Таисия");
        res.add("Тамара");

        // 115 - 126 // 85 - 91 %
        res.add("Серафима");
        res.add("Сандра");
        res.add("Николь");
        res.add("Сильвия");
        res.add("Станислава");
        res.add("Ульяна");
        res.add("Фаина");
        res.add("Юлиана");
        res.add("Эльвира");
        res.add("Дина");
        res.add("Ярослава");

        // 127 - 168 // 92 - 96 %
        res.add("Мелания");
        res.add("Бажена");
        res.add("Божена");
        res.add("Берта");
        res.add("Белла");
        res.add("Вета");
        res.add("Виола");
        res.add("Вивиана");
        res.add("Венера");
        res.add("Аврора");
        res.add("Ванесса");
        res.add("Габриэлла");
        res.add("Герда");
        res.add("Глория");
        res.add("Грета");
        res.add("Даниэла");
        res.add("Доминика");
        res.add("Дарьяна");
        res.add("Джулия");
        res.add("Есения");
        res.add("Дженни");
        res.add("Ждана");
        res.add("Жасмин");
        res.add("Зарина");
        res.add("Земфира");
        res.add("Иванна");
        res.add("Ида");
        res.add("Изольда");
        res.add("Иоанна");
        res.add("Изабелла");
        res.add("Илона");
        res.add("Мальвина");
        res.add("Мира");
        res.add("Мишель");
        res.add("Млада");
        res.add("Малика");
        res.add("Марта");
        res.add("Милана");
        res.add("Милослава");
        res.add("Мирослава");
        res.add("Мия");
        res.add("Моника");

        // 169 - 185 // 97 - 100 %
        res.add("Урсула");
        res.add("Хлоя");
        res.add("Милолика");
        res.add("Хельга");
        res.add("Эвелина");
        res.add("Элеонора");
        res.add("Элла");
        res.add("Эмма");
        res.add("Эсмеральда");
        res.add("Эльза");
        res.add("Эмилия");
        res.add("Шанель");
        res.add("Шейла");
        res.add("Шарлотта");
        res.add("Эстер");
        res.add("Роберта");
        res.add("Эшли");

        return res;
    }
}
