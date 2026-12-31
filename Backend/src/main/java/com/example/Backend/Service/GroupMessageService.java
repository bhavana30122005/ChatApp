package com.example.Backend.Service;

import com.example.Backend.Model.Group;
import com.example.Backend.Model.GroupMessage;
import com.example.Backend.Model.User;
import com.example.Backend.Repository.GroupMessageRepository;
import com.example.Backend.Repository.GroupRepository;
import com.example.Backend.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GroupMessageService {

    @Autowired
    private GroupMessageRepository groupMessageRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // Track unread counts: key = groupId + "_" + userId
    private Map<String, Integer> groupUnreadCounts = new ConcurrentHashMap<>();

    public List<GroupMessage> getMessagesByGroupId(Long groupId) {
        return groupMessageRepository.findByGroupIdOrderByTimestampAsc(groupId);
    }

    public List<GroupMessage> getRecentMessages(Long groupId) {
        return groupMessageRepository.findRecentMessagesByGroupId(groupId);
    }

    public GroupMessage getLastMessage(Long groupId) {
        return groupMessageRepository.findLastMessageByGroupId(groupId);
    }

    public Long getUnreadCountForGroup(Long groupId, Long userId) {
        String key = groupId + "_" + userId;
        Integer count = groupUnreadCounts.get(key);
        System.out.println("🔍 getUnreadCountForGroup - groupId: " + groupId + ", userId: " + userId + ", count: " + (count != null ? count : 0));
        return count != null ? count.longValue() : 0L;
    }

    @Transactional
    public void markGroupMessagesAsSeen(Long groupId, Long userId) {
        String key = groupId + "_" + userId;
        // ✅ Reset count to 0
        groupUnreadCounts.put(key, 0);

        Map<String, Object> response = new HashMap<>();
        response.put("groupId", groupId);
        response.put("userId", userId);
        response.put("unreadCount", 0);

        messagingTemplate.convertAndSendToUser(String.valueOf(userId), "/topic/group/unread", response);

        System.out.println("✅ Marked group " + groupId + " messages as seen for user " + userId + " - reset to 0");
    }

    @Transactional
    public GroupMessage sendMessage(Long senderId, Long groupId, String content) {

        System.out.println("📨 Sending message to group: " + groupId + " from user: " + senderId);

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        GroupMessage msg = new GroupMessage();
        msg.setSender(sender);
        msg.setGroup(group);
        msg.setContent(content);
        msg.setTimestamp(LocalDateTime.now());

        GroupMessage saved = groupMessageRepository.save(msg);

        System.out.println("✅ Message saved with id: " + saved.getId());

        // ✅ Update unread counts for all members except sender
        List<User> members = userRepository.findAll();
        int updatedCount = 0;

        for (User member : members) {
            // Skip the sender
            if (member.getId().equals(senderId)) {
                continue;
            }

            // Check if user is member of this group
            boolean isMember = groupRepository.isUserMember(groupId, member.getId());

            if (isMember) {
                String key = groupId + "_" + member.getId();
                // ✅ Get current count, add 1
                int currentCount = groupUnreadCounts.getOrDefault(key, 0);
                int newCount = currentCount + 1;
                groupUnreadCounts.put(key, newCount);
                updatedCount++;

                Map<String, Object> update = new HashMap<>();
                update.put("groupId", groupId);
                update.put("userId", member.getId());
                update.put("unreadCount", newCount);

                System.out.println("📊 User " + member.getId() + " unread count: " + currentCount + " -> " + newCount);
                messagingTemplate.convertAndSendToUser(String.valueOf(member.getId()), "/topic/group/unread", update);
            }
        }

        System.out.println("📊 Updated unread counts for " + updatedCount + " members in group " + groupId);
        System.out.println("📊 Current map: " + groupUnreadCounts);

        // Broadcast to group topic
        messagingTemplate.convertAndSend("/topic/group/" + groupId, saved);

        return saved;
    }

    @Transactional
    public void deleteMessage(Long messageId, Long requestingUserId) {
        GroupMessage message = groupMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getSender().getId().equals(requestingUserId)) {
            throw new RuntimeException("You can only delete your own messages");
        }

        groupMessageRepository.delete(message);

        messagingTemplate.convertAndSend("/topic/group/delete/" + message.getGroup().getId(), messageId);
    }
}