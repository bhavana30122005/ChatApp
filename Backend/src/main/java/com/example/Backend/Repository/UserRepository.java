package com.example.Backend.Repository;

import com.example.Backend.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find by username for authentication
    Optional<User> findByUsername(String username);

    // Find by email for authentication
    Optional<User> findByEmail(String email);

    // Check if email exists
    Boolean existsByEmail(String email);

    // Check if username exists
    Boolean existsByUsername(String username);

    // Find all users except current user
    @Query("SELECT u FROM User u WHERE u.id != :userId")
    List<User> findAllExceptUserId(@Param("userId") Long userId);

    // Search users by username or email (for adding to groups)
    @Query("SELECT u FROM User u WHERE u.username LIKE %:search% OR u.email LIKE %:search%")
    List<User> searchUsers(@Param("search") String search);

    // Find users by IDs list
    @Query("SELECT u FROM User u WHERE u.id IN :userIds")
    List<User> findByIds(@Param("userIds") List<Long> userIds);

    // Get all active users
//    List<User> findByStatusActiveTrue();
}