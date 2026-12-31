package com.example.Backend.Service;

import com.example.Backend.Model.Group;
import com.example.Backend.Model.GroupMember;
import com.example.Backend.Model.User;
import com.example.Backend.Repository.GroupMemberRepository;
import com.example.Backend.Repository.GroupRepository;
import com.example.Backend.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class GroupService {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/groups/";

    @Transactional
    public Group createGroup(String name, String description, Long createdBy,
                             List<Long> memberIds, MultipartFile groupPicture) {

        User creator = userRepository.findById(createdBy)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + createdBy));

        Group group = new Group();
        group.setName(name);
        group.setDescription(description);
        group.setCreatedBy(creator);

        if (groupPicture != null && !groupPicture.isEmpty()) {
            try {
                String fileName = saveGroupPicture(groupPicture);
                group.setGroupPicture("/uploads/groups/" + fileName);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save group picture", e);
            }
        }

        Group savedGroup = groupRepository.save(group);

        if (!memberIds.contains(createdBy)) {
            memberIds.add(createdBy);
        }

        List<Long> uniqueMembers = memberIds.stream().distinct().toList();

        for (Long userId : uniqueMembers) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

            GroupMember gm = new GroupMember();
            gm.setGroup(savedGroup);
            gm.setUser(user);
            gm.setJoinedAt(LocalDateTime.now());

            groupMemberRepository.save(gm);

            messagingTemplate.convertAndSend(
                    "/topic/groups/" + user.getId(),
                    savedGroup
            );
        }

        return savedGroup;
    }

    public List<Group> getUserGroups(Long userId) {
        return groupRepository.findDistinctByMembersUser_IdOrderByCreatedAtDesc(userId);
    }

    public Group getGroupById(Long groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + groupId));
    }

    @Transactional
    public Group updateGroupPicture(Long groupId, MultipartFile groupPicture, Long requestingUserId) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + groupId));

        System.out.println("🔍 Group found: " + group.getName());
        System.out.println("🔍 Group creator ID: " + group.getCreatedBy().getId());
        System.out.println("🔍 Requesting user ID: " + requestingUserId);

        if (!group.getCreatedBy().getId().equals(requestingUserId)) {
            throw new RuntimeException("Only group admin can update group picture");
        }

        if (groupPicture != null && !groupPicture.isEmpty()) {
            try {
                if (group.getGroupPicture() != null) {
                    deleteOldGroupPicture(group.getGroupPicture());
                }

                String fileName = saveGroupPicture(groupPicture);
                group.setGroupPicture("/uploads/groups/" + fileName);
                System.out.println("✅ Picture saved: " + fileName);
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to save group picture: " + e.getMessage());
            }
        }

        Group updatedGroup = groupRepository.save(group);

        List<User> members = groupMemberRepository.findUsersByGroupId(groupId);
        for (User member : members) {
            messagingTemplate.convertAndSend("/topic/groups/" + member.getId(), updatedGroup);
        }

        return updatedGroup;
    }

    @Transactional
    public Group updateGroup(Long groupId, String name, String description,
                             MultipartFile groupPicture, Long requestingUserId) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + groupId));

        if (!group.getCreatedBy().getId().equals(requestingUserId)) {
            throw new RuntimeException("Only group creator can update group");
        }

        if (name != null && !name.isEmpty()) {
            group.setName(name);
        }

        if (description != null) {
            group.setDescription(description);
        }

        if (groupPicture != null && !groupPicture.isEmpty()) {
            try {
                if (group.getGroupPicture() != null) {
                    deleteOldGroupPicture(group.getGroupPicture());
                }

                String fileName = saveGroupPicture(groupPicture);
                group.setGroupPicture("/uploads/groups/" + fileName);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save group picture", e);
            }
        }

        Group updatedGroup = groupRepository.save(group);

        List<User> members = groupMemberRepository.findUsersByGroupId(groupId);
        for (User member : members) {
            messagingTemplate.convertAndSend("/topic/groups/" + member.getId(), updatedGroup);
        }

        return updatedGroup;
    }

    @Transactional
    public void deleteGroup(Long groupId, Long requestingUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + groupId));

        if (!group.getCreatedBy().getId().equals(requestingUserId)) {
            throw new RuntimeException("Only group creator can delete group");
        }

        List<User> members = groupMemberRepository.findUsersByGroupId(groupId);
        groupMemberRepository.deleteByGroupId(groupId);

        if (group.getGroupPicture() != null) {
            deleteOldGroupPicture(group.getGroupPicture());
        }

        groupRepository.delete(group);

        for (User member : members) {
            messagingTemplate.convertAndSend("/topic/groups/delete/" + member.getId(), groupId);
        }
    }

    private String saveGroupPicture(MultipartFile file) throws IOException {
        // ✅ Create directory if not exists
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            System.out.println("📁 Created groups upload directory: " + created);
            System.out.println("📁 Directory path: " + uploadDir.getAbsolutePath());
        }

        System.out.println("📁 Upload directory exists: " + uploadDir.exists());
        System.out.println("📁 Upload directory path: " + uploadDir.getAbsolutePath());
        System.out.println("📁 File original name: " + file.getOriginalFilename());
        System.out.println("📁 File size: " + file.getSize() + " bytes");

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR + fileName);

        Files.copy(file.getInputStream(), filePath);
        System.out.println("✅ File saved: " + filePath);

        return fileName;
    }

    private void deleteOldGroupPicture(String picturePath) {
        if (picturePath != null && !picturePath.isEmpty()) {
            String fileName = picturePath.substring(picturePath.lastIndexOf("/") + 1);
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            try {
                Files.deleteIfExists(filePath);
                System.out.println("🗑️ Deleted old picture: " + filePath);
            } catch (IOException e) {
                System.err.println("Failed to delete old group picture: " + e.getMessage());
            }
        }
    }
}