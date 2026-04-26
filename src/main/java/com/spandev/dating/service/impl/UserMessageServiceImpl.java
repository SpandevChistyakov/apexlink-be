package com.spandev.dating.service.impl;

import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.Message;
import com.spandev.dating.entity.OutboxMessage;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.messages.InitiatorType;
import com.spandev.dating.enums.messages.MessageType;
import com.spandev.dating.exception.message.MessageTooLongException;
import com.spandev.dating.exception.message.SelfMessageException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.repository.OutboxMessageRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserMessageService;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

import static com.spandev.dating.constant.Constants.MSG_MAX_LENGTH;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserMessageServiceImpl implements UserMessageService {

    private final MessageRepository messageRepository;

    private final OutboxMessageRepository outboxMessageRepository;

    private final UserRepository userRepository;

    private final MapperUtil mapperUtil;

    /**
     * Обрабатывает входящее сообщение от пользователя и сохраняет его в базу данных.
     * <p>
     * В рамках одной транзакции выполняются следующие операции:
     * <ul>
     *   <li>Проверка возможности отправки сообщения</li>
     *   <li>Сохранение сообщения в таблицу {@code messages}</li>
     *   <li>Сохранение события в таблицу {@code outbox_messages} для асинхронной обработки</li>
     * </ul>
     * <p>
     * Запись в outbox будет прочитана через Change Data Capture и доставлена
     * получателю через WebSocket.
     *
     * @param msgDto      данные сообщения
     * @param currentUser текущий аутентифицированный пользователь (отправитель)
     * @throws SelfMessageException    если пользователь пытается написать самому себе
     * @throws MessageTooLongException если длина сообщения превышает допустимую
     * @throws UserNotFoundException   если получатель не найден
     */
    @Override
    @Transactional
    public void processMessage(MessageDto msgDto, User currentUser) {

        checkIfMsgPostAllowed(msgDto, currentUser);
        Message msg = saveMsg(msgDto, currentUser);
        saveOutboxMsg(msg);
    }

    private void checkIfMsgPostAllowed(MessageDto msgDto, User currentUser) {

        if (msgDto.getChatId().equals(currentUser.getUuidId())) {
            log.warn("User {} attempted to send message to self", currentUser.getUuidId());
            throw new SelfMessageException();
        }

        if (msgDto.getContent().length() > MSG_MAX_LENGTH) {
            log.warn("Message too long: {} chars (max: {})", msgDto.getContent().length(), MSG_MAX_LENGTH);
            throw new MessageTooLongException();
        }
    }

    private Message saveMsg(MessageDto msgDto, User currentUser) {

        Map<String, User> users = getUsers(msgDto, currentUser);
        Message answerToMsg = getAnswerToMsg(msgDto.getAnswerTo());

        Message msg = new Message()
                .setRecipient(users.get("recipient"))
                .setInitiator(users.get("initiator"))
                .setClientMessageId(msgDto.getClientMessageId())
                .setInitiatorType(InitiatorType.valueOf(msgDto.getInitiatorType()))
                .setContent(msgDto.getContent())
                .setMessageType(MessageType.valueOf(msgDto.getMessageType()))
                .setAnswerTo(answerToMsg)
                .setCreatedAt(Instant.now())
                .setChecked(false);

        return messageRepository.save(msg);
    }

    private Map<String, User> getUsers(MessageDto msgDto, User currentUser) {

        Map<String, User> res = new HashMap<>();

        List<UUID> userUuids = List.of(msgDto.getChatId(), currentUser.getUuidId());
        List<User> users = userRepository.findAllByUuidIdIn(userUuids);

        User recipient = users
                .stream()
                .filter(u -> u.getUuidId().equals(msgDto.getChatId()))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("Recipient not found: {}", msgDto.getChatId());
                    return new UserNotFoundException();
                });
        User initiator = users
                .stream()
                .filter(u -> u.getUuidId().equals(currentUser.getUuidId()))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("Initiator not found: {}", currentUser.getUuidId());
                    return new UserNotFoundException();
                });

        res.put("recipient", recipient);
        res.put("initiator", initiator);

        return res;
    }

    private Message getAnswerToMsg(Long msgId) {

        if (msgId == null) return null;
        Optional<Message> msg = messageRepository.findById(msgId);

        return msg.orElse(null);
    }

    private void saveOutboxMsg(Message msg) {

        Map<String, Object> payload = getPayloadObj(msg);

        String payloadJson = mapperUtil.objToJsonString(payload);

        OutboxMessage outboxMsg = new OutboxMessage()
                .setAggregateId(msg.getId())
                .setAggregateType("MESSAGE")
                .setEventType("MESSAGE_CREATED")
                .setPayload(payloadJson)
                .setClientMessageId(msg.getClientMessageId());

        outboxMessageRepository.save(outboxMsg);

        log.debug("Outbox message saved for message_id: {}", msg.getId());
    }

    private Map<String, Object> getPayloadObj(Message msg) {

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message_id", msg.getId());
        payload.put("client_message_id", String.valueOf(msg.getClientMessageId()));
        payload.put("recipient_id", msg.getRecipient().getUuidId().toString());
        payload.put("initiator_id", msg.getInitiator().getUuidId().toString());
        payload.put("initiator_type", msg.getInitiatorType().name());
        payload.put("content", msg.getContent());
        payload.put("message_type", msg.getMessageType().name());
        payload.put("answer_to", msg.getAnswerTo() != null ? msg.getAnswerTo().getId() : null);
        payload.put("checked", false);
        payload.put("created_at", Instant.now().toString());

        return payload;
    }
}
