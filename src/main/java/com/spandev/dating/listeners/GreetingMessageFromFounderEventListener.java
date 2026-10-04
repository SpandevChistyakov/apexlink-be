package com.spandev.dating.listeners;

import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.Gender;
import com.spandev.dating.events.GreetingMessageFromFounderEvent;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class GreetingMessageFromFounderEventListener {

    private final UserMessageService messageService;

    private final UserRepository userRepository;

    @Value("${app.founder-id}")
    private long founderId;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMessageEvent(GreetingMessageFromFounderEvent event) {

        MessageDto dto = new MessageDto()
                .setChatId(event.getNewUser().getUuidId())
                .setClientMessageId(UUID.randomUUID())
                .setContent(content(event.getNewUser()));

        User founder = userRepository.findById(founderId).orElseThrow();
        messageService.processMessage(dto, founder);
    }

    private String content(User newUser) {

        String greeting = (newUser.getName() == null || newUser.getName().isBlank())
                ? "Привет!"
                : "Привет, " + newUser.getName() + "!";

        String registered = Gender.MALE.equals(newUser.getGender()) ? "зарегистрировался" : "зарегистрировалась";
        String youAre = Gender.MALE.equals(newUser.getGender()) ? "один" : "одна";

        return """
                %s
                
                Спасибо, что %s. Ты %s из первых — и это очень важно для меня.
                
                Меня зовут Андрей, я делаю ApexLink один. Чтобы платформа работала, нужны 3 шага:
                
                1. Заполни профиль — имя, возраст, город, немного о себе, до 6 фото.
                2. Пройди верификацию — фото с листком бумаги, на котором от руки написано «ApexLink-Beta» и сегодняшняя дата. Проверяю вручную, обычно за пару часов.
                3. Открывай чаты — после верификации сможешь искать людей и писать им.
                
                Зачем верификация?
                Чтобы здесь были только живые люди. Без ботов, без фейков.
                
                После верификации откроется чат со мной — хочу услышать твоё мнение о платформе.
                Если что-то не получается или есть вопросы — пиши мне лично в этом чате или в поддержку, как тебе удобно.
                
                Спасибо, что ты здесь.
                
                Андрей
                """.formatted(greeting, registered, youAre);
    }
}
