package com.example.Backend.Controller;

import com.example.Backend.DTO.CreateGroupRequest;
import com.example.Backend.Model.Group;
import com.example.Backend.Model.User;
import com.example.Backend.Service.GroupMemberService;
import com.example.Backend.Service.GroupService;
import com.example.Backend.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin(origins = "http://localhost:3000")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @Autowired
    private GroupMemberService groupMemberService;

    @Autowired
    private UserService userService;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<?> createGroup(
            @RequestParam("name") String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("createdBy") Long createdBy,
            @RequestParam(value = "memberIds", required = false) List<Long> memberIds,
            @RequestParam(value = "groupPicture", required = false) MultipartFile groupPicture,
            Authentication authentication) {
        try {
            Group created = groupService.createGroup(
                    name, description, createdBy,
                    memberIds != null ? memberIds : List.of(),
                    groupPicture
            );
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createGroupJson(@RequestBody CreateGroupRequest request) {
        try {
            Group created = groupService.createGroup(
                    request.getName(),
                    null,
                    request.getCreatedBy(),
                    request.getMemberIds() != null ? request.getMemberIds() : List.of(),
                    null
            );
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Group>> getUserGroups(@PathVariable Long userId) {
        try {
            List<Group> groups = groupService.getUserGroups(userId);
            return ResponseEntity.ok(groups);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroupById(@PathVariable Long groupId) {
        try {
            Group group = groupService.getGroupById(groupId);
            return ResponseEntity.ok(group);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @PutMapping(value = "/{groupId}/picture", consumes = {"multipart/form-data"})
    public ResponseEntity<?> updateGroupPicture(
            @PathVariable Long groupId,
            @RequestParam("groupPicture") MultipartFile groupPicture,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User currentUser = userService.getCurrentUser(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Group updated = groupService.updateGroupPicture(groupId, groupPicture, currentUser.getId());
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping(value = "/{groupId}", consumes = {"multipart/form-data"})
    public ResponseEntity<?> updateGroup(
            @PathVariable Long groupId,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "groupPicture", required = false) MultipartFile groupPicture,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User currentUser = userService.getCurrentUser(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Group updated = groupService.updateGroup(groupId, name, description, groupPicture, currentUser.getId());
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<?> deleteGroup(
            @PathVariable Long groupId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User currentUser = userService.getCurrentUser(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            groupService.deleteGroup(groupId, currentUser.getId());
            return ResponseEntity.ok("Group deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<User>> getMembers(@PathVariable Long groupId) {
        try {
            List<User> members = groupMemberService.getMembersByGroupId(groupId);
            return ResponseEntity.ok(members);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/{groupId}/members/{userId}")
    public ResponseEntity<?> addMember(
            @PathVariable Long groupId,
            @PathVariable Long userId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User currentUser = userService.getCurrentUser(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            groupMemberService.addMember(groupId, userId, currentUser.getId());
            return ResponseEntity.ok("Member added successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<?> removeMember(
            @PathVariable Long groupId,
            @PathVariable Long userId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User currentUser = userService.getCurrentUser(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            groupMemberService.removeMember(groupId, userId, currentUser.getId());
            return ResponseEntity.ok("Member removed successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{groupId}/is-member/{userId}")
    public ResponseEntity<Boolean> isUserMember(
            @PathVariable Long groupId,
            @PathVariable Long userId) {
        try {
            boolean isMember = groupMemberService.isUserMember(groupId, userId);
            return ResponseEntity.ok(isMember);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{groupId}/member-count")
    public ResponseEntity<Integer> getMemberCount(@PathVariable Long groupId) {
        try {
            int count = groupMemberService.getMemberCount(groupId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
}