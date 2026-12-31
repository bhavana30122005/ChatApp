package com.example.Backend.Service;

import com.example.Backend.DTO.MemberUpdateDTO;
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

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GroupMemberService {

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // ✅ ADD MEMBER TO GROUP
    @Transactional
    public GroupMember addMember(Long groupId, Long userId, Long addedByUserId) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + groupId));

        // Check if adder is group member
        if (!groupMemberRepository.existsByGroupIdAndUserId(groupId, addedByUserId)) {
            throw new RuntimeException("You are not a member of this group");
        }

        // Check if user is already member
        if (groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new RuntimeException("User is already a member of this group");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        GroupMember gm = new GroupMember();
        gm.setGroup(group);
        gm.setUser(user);
        gm.setJoinedAt(LocalDateTime.now());

        GroupMember saved = groupMemberRepository.save(gm);

        // Notify all members about new member using DTO
        List<User> allMembers = groupMemberRepository.findUsersByGroupId(groupId);
        MemberUpdateDTO memberDTO = new MemberUpdateDTO("ADD", user);

        for (User member : allMembers) {
            messagingTemplate.convertAndSend("/topic/group/" + groupId + "/members", memberDTO);
        }

        // Send group update to new member
        messagingTemplate.convertAndSend("/topic/groups/" + userId, group);

        return saved;
    }

    // ✅ REMOVE MEMBER FROM GROUP
    @Transactional
    public void removeMember(Long groupId, Long userId, Long removedByUserId) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + groupId));

        // Check if remover is creator or themselves
        if (!group.getCreatedBy().getId().equals(removedByUserId) && !removedByUserId.equals(userId)) {
            throw new RuntimeException("Only group creator can remove other members");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        groupMemberRepository.deleteByGroupIdAndUserId(groupId, userId);

        // Notify all members about removal using DTO
        List<User> allMembers = groupMemberRepository.findUsersByGroupId(groupId);
        MemberUpdateDTO memberDTO = new MemberUpdateDTO("REMOVE", user);

        for (User member : allMembers) {
            messagingTemplate.convertAndSend("/topic/group/" + groupId + "/members", memberDTO);
        }

        // Notify removed user
        messagingTemplate.convertAndSend("/topic/groups/remove/" + userId, groupId);
    }

    // ✅ GET MEMBERS OF GROUP
    public List<User> getMembersByGroupId(Long groupId) {
        return groupMemberRepository.findUsersByGroupId(groupId);
    }

    // ✅ CHECK IF USER IS MEMBER
    public boolean isUserMember(Long groupId, Long userId) {
        return groupMemberRepository.existsByGroupIdAndUserId(groupId, userId);
    }

    // ✅ GET MEMBER COUNT
    public int getMemberCount(Long groupId) {
        return groupMemberRepository.findByGroupId(groupId).size();
    }

    // ✅ GET ALL GROUPS OF A USER
    public List<Group> getUserGroups(Long userId) {
        return groupRepository.findDistinctByMembersUser_IdOrderByCreatedAtDesc(userId);
    }
}