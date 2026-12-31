package com.example.Backend.Repository;

import com.example.Backend.Model.GroupMember;
import com.example.Backend.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    // Get all members of a group
    List<GroupMember> findByGroupId(Long groupId);

    // Get all groups of a user
    List<GroupMember> findByUserId(Long userId);

    // Get all users in a group (as User objects)
    @Query("SELECT gm.user FROM GroupMember gm WHERE gm.group.id = :groupId")
    List<User> findUsersByGroupId(@Param("groupId") Long groupId);

    // Check if user is member
    @Query("SELECT CASE WHEN COUNT(gm) > 0 THEN true ELSE false END FROM GroupMember gm WHERE gm.group.id = :groupId AND gm.user.id = :userId")
    boolean existsByGroupIdAndUserId(@Param("groupId") Long groupId, @Param("userId") Long userId);

    // Delete a member from group
    @Modifying
    @Transactional
    void deleteByGroupIdAndUserId(Long groupId, Long userId);

    // Delete all members of a group (when group is deleted)
    @Modifying
    @Transactional
    void deleteByGroupId(Long groupId);

    // Get member count for multiple groups
    @Query("SELECT gm.group.id, COUNT(gm) FROM GroupMember gm WHERE gm.group.id IN :groupIds GROUP BY gm.group.id")
    List<Object[]> countMembersForGroups(@Param("groupIds") List<Long> groupIds);

    // Find specific member
    @Query("SELECT gm FROM GroupMember gm WHERE gm.group.id = :groupId AND gm.user.id = :userId")
    GroupMember findByGroupIdAndUserId(@Param("groupId") Long groupId, @Param("userId") Long userId);
}