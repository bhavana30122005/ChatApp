package com.example.Backend.Controller;

import com.example.Backend.DTO.GroupMessageDTO;
import com.example.Backend.Model.GroupMessage;
import com.example.Backend.Service.GroupMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "http://localhost:3000")
public class GroupMessageController {

    @Autowired
    private GroupMessageService groupMessageService;

    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<GroupMessage>> getMessages(@PathVariable Long groupId) {
        try {
            List<GroupMessage> messages = groupMessageService.getMessagesByGroupId(groupId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/group/{groupId}/last")
    public ResponseEntity<GroupMessage> getLastMessage(@PathVariable Long groupId) {
        try {
            GroupMessage message = groupMessageService.getLastMessage(groupId);
            return ResponseEntity.ok(message);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // ✅ GET UNREAD COUNT FOR GROUP
    @GetMapping("/group/{groupId}/unread/{userId}")
    public ResponseEntity<Long> getUnreadCountForGroup(
            @PathVariable Long groupId,
            @PathVariable Long userId
    ) {
        try {
            Long count = groupMessageService.getUnreadCountForGroup(groupId, userId);
            System.out.println("🔍 API getUnreadCountForGroup - groupId: " + groupId + ", userId: " + userId + ", count: " + count);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // ✅ MARK GROUP MESSAGES AS SEEN
    @PutMapping("/group/{groupId}/seen/{userId}")
    public ResponseEntity<?> markGroupMessagesAsSeen(
            @PathVariable Long groupId,
            @PathVariable Long userId
    ) {
        try {
            System.out.println("👁️ API markGroupMessagesAsSeen - groupId: " + groupId + ", userId: " + userId);
            groupMessageService.markGroupMessagesAsSeen(groupId, userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error marking group messages as seen: " + e.getMessage());
        }
    }

    @GetMapping("/group/{groupId}/recent")
    public ResponseEntity<List<GroupMessage>> getRecentMessages(@PathVariable Long groupId) {
        try {
            List<GroupMessage> messages = groupMessageService.getRecentMessages(groupId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody GroupMessageDTO dto) {
        try {
            GroupMessage saved = groupMessageService.sendMessage(
                    dto.getSenderId(),
                    dto.getGroupId(),
                    dto.getContent()
            );
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<?> deleteMessage(
            @PathVariable Long messageId,
            @RequestParam Long userId
    ) {
        try {
            groupMessageService.deleteMessage(messageId, userId);
            return ResponseEntity.ok("Message deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}