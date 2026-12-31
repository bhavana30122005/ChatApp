package com.example.Backend.Repository;

import com.example.Backend.Model.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    @Query("SELECT DISTINCT g FROM Group g JOIN g.members m WHERE m.user.id = :userId ORDER BY g.createdAt DESC")
    List<Group> findDistinctByMembersUser_IdOrderByCreatedAtDesc(@Param("userId") Long userId);

    List<Group> findByNameContainingIgnoreCase(String name);

    List<Group> findByCreatedById(Long createdById);

    @Query("SELECT g FROM Group g LEFT JOIN FETCH g.members WHERE g.id = :groupId")
    Optional<Group> findByIdWithMembers(@Param("groupId") Long groupId);

    @Query("SELECT COUNT(m) FROM GroupMember m WHERE m.group.id = :groupId")
    int countMembersByGroupId(@Param("groupId") Long groupId);

    // ✅ Check if user is member of group
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM GroupMember m WHERE m.group.id = :groupId AND m.user.id = :userId")
    boolean isUserMember(@Param("groupId") Long groupId, @Param("userId") Long userId);
}