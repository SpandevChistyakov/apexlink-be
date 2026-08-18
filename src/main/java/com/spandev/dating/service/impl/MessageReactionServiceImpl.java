package com.spandev.dating.service.impl;

import com.spandev.dating.dto.messages.PostReactionDto;
import com.spandev.dating.entity.Message;
import com.spandev.dating.entity.MessageReaction;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.MessageReactionEvent;
import com.spandev.dating.exception.common.EntityNotFoundException;
import com.spandev.dating.exception.message.MessageReactionLimitReachedException;
import com.spandev.dating.exception.message.ReactionAlreadyExistsException;
import com.spandev.dating.repository.MessageReactionRepository;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.service.iface.MessageReactionService;
import com.spandev.dating.service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageReactionServiceImpl implements MessageReactionService {

    private final MessageReactionRepository reactionRepository;

    private final MessageRepository messageRepository;

    private final CacheUtil cacheUtil;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void sendReaction(PostReactionDto reactionDto, User currentUser) {

        checkSendingAllowed(reactionDto, currentUser);

        Message message = messageRepository.findWithAuthorByClientMessageId(reactionDto.getClientMessageId())
                .orElseThrow(EntityNotFoundException::new);

        UUID clientMessageId = reactionDto.getClientMessageId();
        MessageReaction reaction = buildReaction(reactionDto, currentUser, message);
        cacheUtil.evictMessageReactionCache(clientMessageId);

        reactionExists(reactionDto, message, currentUser);
        reactionRepository.save(reaction);
        eventPublisher.publishEvent(
                new MessageReactionEvent()
                        .setClientMessageId(clientMessageId)
                        .setCurrentUserUuid(currentUser.getUuidId())
                        .setChatMateUuid(reactionDto.getChatId())
        );
    }

    @Override
    @Transactional
    public void deleteReaction(UUID clientMessageId, UUID chatId, Long emojiId, User currentUser) {

        checkDeletionAllowed(clientMessageId, chatId, currentUser);
        reactionRepository.deleteByIdAndClientMessageIdAndAuthorUuid(emojiId, clientMessageId, currentUser.getUuidId());
        cacheUtil.evictMessageReactionCache(clientMessageId);

        eventPublisher.publishEvent(
                new MessageReactionEvent()
                        .setClientMessageId(clientMessageId)
                        .setCurrentUserUuid(currentUser.getUuidId())
                        .setChatMateUuid(chatId)
        );
    }

    private void checkDeletionAllowed(UUID clientMessageId, UUID chatId, User currentUser) {

        Message message = messageRepository.findByClientMessageIdWithUsers(clientMessageId)
                .orElseThrow(EntityNotFoundException::new);

        if (!Objects.equals(message.getInitiator().getUuidId(), chatId)) {

            throw new IllegalStateException();
        }
        if (!Objects.equals(message.getRecipient().getUuidId(), currentUser.getUuidId())) {

            throw new IllegalStateException();
        }
    }

    private void checkSendingAllowed(PostReactionDto reactionDto, User currentUser) {

        if (Objects.equals(reactionDto.getChatId(), currentUser.getUuidId())) {

            log.error("""
                    
                    Self-chat is not allowed
                    User UUID: {},
                    Chat ID: {}
                    """, currentUser.getUuidId(), reactionDto.getChatId());
            throw new IllegalStateException();
        }

        boolean premiumUser = currentUser.getPremium().isAfter(Instant.now());
        UUID clientMessageId = reactionDto.getClientMessageId();
        UUID userUuid = currentUser.getUuidId();
        int userReactions = reactionRepository.countByMessageAndUser(clientMessageId, userUuid);
        if ((premiumUser && userReactions >= 3) || (!premiumUser && userReactions > 0)) {

            log.warn("""
                    
                    Message reactions limit reached
                    User: {},
                    MessageClientId: {}
                    """, currentUser.getUuidId(), reactionDto.getClientMessageId());
            throw new MessageReactionLimitReachedException("Message reactions limit reached");
        }
    }

    private MessageReaction buildReaction(PostReactionDto reactionDto, User currentUser, Message message) {

        UUID authorUuid = message.getInitiator().getUuidId();
        if (!Objects.equals(authorUuid, reactionDto.getChatId())) {

            log.error("""
                    
                    Unexpected error
                    Message author UUID must be: {},
                    Actual UUID is: {}
                    """, reactionDto.getChatId(), authorUuid);
            throw new IllegalStateException();
        }

        return new MessageReaction()
                .setAuthor(currentUser)
                .setMessage(message)
                .setEmoji(reactionDto.getEmoji());
    }

    private void reactionExists(PostReactionDto reactionDto, Message message, User currentUser) {

        boolean exists = reactionRepository.existsByMessageAndAuthorAndEmoji(
                message.getId(),
                currentUser.getId(),
                reactionDto.getEmoji()
        );

        if (exists) {
            log.warn("Reaction already exists: user={}, message={}, emoji={}",
                    currentUser.getUuidId(), reactionDto.getClientMessageId(), reactionDto.getEmoji());
            throw new ReactionAlreadyExistsException("You already reacted with this emoji");
        }
    }
}
