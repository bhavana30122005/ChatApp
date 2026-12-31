package com.example.Backend.Controller;

import com.example.Backend.DTO.GroupMessageDTO;
import com.example.Backend.DTO.MessageDTO;
import com.example.Backend.Model.*;
import com.example.Backend.Repository.GroupMemberRepository;
import com.example.Backend.Repository.GroupRepository;
import com.example.Backend.Repository.UserRepository;
import com.example.Backend.Service.GroupMessageService;
import com.example.Backend.Service.MessageService;
import com.example.Backend.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ChatController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private GroupMessageService groupMessageService;

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload MessageDTO dto,
                            StompHeaderAccessor headerAccessor) {

        try {

            User sender = userRepository.findById(dto.getSenderId())
                    .orElseThrow(() -> new RuntimeException("Sender not found"));

            User receiver = userRepository.findById(dto.getReceiverId())
                    .orElseThrow(() -> new RuntimeException("Receiver not found"));

            Message msg = new Message();
            msg.setSender(sender);
            msg.setReceiver(receiver);
            msg.setContent(dto.getContent());
            msg.setStatus(Status.SENT);
            msg.setTimestamp(LocalDateTime.now());

            Message saved = messageService.saveMessage(msg);

            // Store userId in session
            if (headerAccessor.getSessionAttributes() != null) {
                headerAccessor.getSessionAttributes().put("userId", dto.getSenderId());
            }

            // Create update object
            Map<String, Object> update = new HashMap<>();
            update.put("senderId", dto.getSenderId());
            update.put("receiverId", dto.getReceiverId());
            update.put("message", saved);
            update.put("lastMessage", saved);

            // Broadcast to BOTH users
            messagingTemplate.convertAndSend(
                    "/topic/messages/update/" + dto.getSenderId(),
                    (Object) update
            );

            messagingTemplate.convertAndSend(
                    "/topic/messages/update/" + dto.getReceiverId(),
                    (Object) update
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @MessageMapping("/sendGroupMessage")
    public void sendGroupMessage(@Payload GroupMessageDTO dto,
                                 StompHeaderAccessor headerAccessor) {

        try {

            if (headerAccessor.getSessionAttributes() != null) {
                headerAccessor.getSessionAttributes().put("userId", dto.getSenderId());
            }

            // ✅ Check if sender is still member of group
            boolean isMember = groupRepository.isUserMember(
                    dto.getGroupId(),
                    dto.getSenderId()
            );

            if (!isMember) {
                throw new RuntimeException("You are no longer a member of this group");
            }

            GroupMessage saved = groupMessageService.sendMessage(
                    dto.getSenderId(),
                    dto.getGroupId(),
                    dto.getContent()
            );

            // ✅ Send ONLY to current members
            List<User> currentMembers =
                    groupMemberRepository.findUsersByGroupId(dto.getGroupId());

            for (User member : currentMembers) {

                messagingTemplate.convertAndSendToUser(
                        String.valueOf(member.getId()),
                        "/topic/group/" + dto.getGroupId(),
                        (Object) saved
                );
            }

            // ✅ Update unread counts only for existing members
            for (User member : currentMembers) {

                if (!member.getId().equals(dto.getSenderId())) {

                    Long unreadCount =
                            groupMessageService.getUnreadCountForGroup(
                                    dto.getGroupId(),
                                    member.getId()
                            );

                    Map<String, Object> unreadUpdate = new HashMap<>();

                    unreadUpdate.put("groupId", dto.getGroupId());
                    unreadUpdate.put("userId", member.getId());
                    unreadUpdate.put("unreadCount", unreadCount);

                    messagingTemplate.convertAndSendToUser(
                            String.valueOf(member.getId()),
                            "/topic/group/unread",
                            (Object) unreadUpdate
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @MessageMapping("/markSeen")
    public void markMessageSeen(@Payload SeenDTO dto) {
        messageService.markMessageAsSeen(
                dto.getMessageId(),
                dto.getUserId()
        );
    }

    @MessageMapping("/heartbeat")
    public void handleHeartbeat(@Payload Map<String, Long> heartbeat,
                                StompHeaderAccessor headerAccessor) {

        Long userId = heartbeat.get("userId");

        if (userId != null) {

            userService.updateLastActive(userId);

            if (headerAccessor.getSessionAttributes() != null) {
                headerAccessor.getSessionAttributes().put("userId", userId);
            }
        }
    }

    @lombok.Data
    public static class SeenDTO {
        private Long messageId;
        private Long userId;
    }
}