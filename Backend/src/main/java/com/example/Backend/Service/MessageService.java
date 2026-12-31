package com.example.Backend.Service;

import com.example.Backend.Model.Message;
import com.example.Backend.Model.Status;
import com.example.Backend.Repository.MessageRepository;
import com.example.Backend.Repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MessageService(MessageRepository messageRepository,
                          UserRepository userRepository,
                          SimpMessagingTemplate messagingTemplate) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public List<Message> getMessagesBetween(Long senderId, Long receiverId) {
        return messageRepository.findMessagesBetweenUsers(senderId, receiverId);
    }

    @Transactional
    public Message saveMessage(Message message) {
        message.setStatus(Status.SENT);
        message.setTimestamp(LocalDateTime.now());
        Message saved = messageRepository.save(message);

        messagingTemplate.convertAndSend("/topic/messages/" + saved.getReceiver().getId(), saved);
        messagingTemplate.convertAndSend("/topic/messages/" + saved.getSender().getId(), saved);

        broadcastMessageUpdate(saved);

        return saved;
    }

    private void broadcastMessageUpdate(Message message) {
        Message lastMessage = getLastMessageBetweenUsers(message.getSender().getId(), message.getReceiver().getId());
        if (lastMessage == null) lastMessage = message;

        MessageUpdate update = new MessageUpdate();
        update.setMessage(message);
        update.setLastMessage(lastMessage);
        update.setSenderId(message.getSender().getId());
        update.setReceiverId(message.getReceiver().getId());

        messagingTemplate.convertAndSend("/topic/messages/update/" + message.getSender().getId(), update);
        messagingTemplate.convertAndSend("/topic/messages/update/" + message.getReceiver().getId(), update);
    }

    public Message getLastMessageBetweenUsers(Long userId1, Long userId2) {
        return messageRepository.findLastMessageBetweenUsers(userId1, userId2);
    }

    @Transactional
    public void markMessagesAsDelivered(Long senderId, Long receiverId) {
        int updated = messageRepository.markMessagesAsDelivered(senderId, receiverId);
        if (updated > 0) {
            MessageStatusDTO dto = new MessageStatusDTO(null, Status.DELIVERED, senderId, receiverId);
            messagingTemplate.convertAndSend("/topic/status/" + senderId, dto);
        }
    }

    @Transactional
    public void markMessageAsSeen(Long messageId, Long receiverId) {
        int updated = messageRepository.markMessageAsSeen(messageId, receiverId);
        if (updated > 0) {
            Message message = messageRepository.findById(messageId).orElse(null);
            if (message != null) {
                MessageStatusDTO dto = new MessageStatusDTO(messageId, Status.SEEN, message.getSender().getId(), receiverId);
                messagingTemplate.convertAndSend("/topic/status/" + message.getSender().getId(), dto);
            }
        }
    }

    @Transactional
    public void markAllMessagesAsSeen(Long senderId, Long receiverId) {
        // ✅ Get all unread messages from sender to receiver
        List<Message> unreadMessages = messageRepository.findBySenderIdAndReceiverIdOrderByTimestampAsc(senderId, receiverId)
                .stream()
                .filter(m -> m.getStatus() != Status.SEEN)
                .toList();

        if (unreadMessages.isEmpty()) return;

        // ✅ Update all unread messages to SEEN
        for (Message message : unreadMessages) {
            message.setStatus(Status.SEEN);
            messageRepository.save(message);

            // ✅ Send status update for each message
            MessageStatusDTO dto = new MessageStatusDTO(message.getId(), Status.SEEN, message.getSender().getId(), message.getReceiver().getId());
            messagingTemplate.convertAndSend("/topic/status/" + message.getSender().getId(), dto);
        }

        System.out.println("✅ Marked " + unreadMessages.size() + " messages as seen between " + senderId + " and " + receiverId);
    }


    public Long getUnreadCount(Long userId) {
        return messageRepository.countByReceiverIdAndStatus(userId, Status.SENT);
    }

    @lombok.Data
    public static class MessageUpdate {
        private Message message;
        private Message lastMessage;
        private Long senderId;
        private Long receiverId;
    }

    @lombok.Data
    public static class MessageStatusDTO {
        private final Long messageId;
        private final Status status;
        private final Long senderId;
        private final Long receiverId;

        public MessageStatusDTO(Long messageId, Status status, Long senderId, Long receiverId) {
            this.messageId = messageId;
            this.status = status;
            this.senderId = senderId;
            this.receiverId = receiverId;
        }
    }
}