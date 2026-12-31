package com.example.Backend.Controller;

import com.example.Backend.Model.Message;
import com.example.Backend.Service.MessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "http://localhost:3000")
public class MessageController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    public MessageController(MessageService messageService,
                             SimpMessagingTemplate messagingTemplate) {
        this.messageService = messageService;
        this.messagingTemplate = messagingTemplate;
    }

    // Fetch messages between users
    @GetMapping("/get")
    public ResponseEntity<List<Message>> getMessages(
            @RequestParam Long senderId,
            @RequestParam Long receiverId
    ) {
        try {
            List<Message> messages = messageService.getMessagesBetween(senderId, receiverId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // Get last message between users
    @GetMapping("/last")
    public ResponseEntity<Message> getLastMessage(
            @RequestParam Long userId1,
            @RequestParam Long userId2
    ) {
        try {
            Message message = messageService.getLastMessageBetweenUsers(userId1, userId2);
            return ResponseEntity.ok(message);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // Mark messages as delivered
    @PutMapping("/delivered/{senderId}/{receiverId}")
    public ResponseEntity<?> markAsDelivered(
            @PathVariable Long senderId,
            @PathVariable Long receiverId
    ) {
        try {
            messageService.markMessagesAsDelivered(senderId, receiverId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error marking as delivered: " + e.getMessage());
        }
    }

    // Mark message as seen
    @PutMapping("/seen/{messageId}/{receiverId}")
    public ResponseEntity<?> markAsSeen(
            @PathVariable Long messageId,
            @PathVariable Long receiverId
    ) {
        try {
            messageService.markMessageAsSeen(messageId, receiverId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error marking as seen: " + e.getMessage());
        }
    }

    // Mark all messages as seen between users
    @PutMapping("/seen/all/{senderId}/{receiverId}")
    public ResponseEntity<?> markAllAsSeen(
            @PathVariable Long senderId,
            @PathVariable Long receiverId
    ) {
        try {
            messageService.markAllMessagesAsSeen(senderId, receiverId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error marking all as seen: " + e.getMessage());
        }
    }

    // Get unread count for a user
    @GetMapping("/unread/{userId}")
    public ResponseEntity<Long> getUnreadCount(@PathVariable Long userId) {
        try {
            Long count = messageService.getUnreadCount(userId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
}