package com.example.Backend.Repository;

import com.example.Backend.Model.Message;
import com.example.Backend.Model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE " +
            "(m.sender.id = :senderId AND m.receiver.id = :receiverId) OR " +
            "(m.sender.id = :receiverId AND m.receiver.id = :senderId) " +
            "ORDER BY m.timestamp ASC")
    List<Message> findMessagesBetweenUsers(@Param("senderId") Long senderId,
                                           @Param("receiverId") Long receiverId);

    List<Message> findBySenderIdAndReceiverIdOrderByTimestampAsc(Long senderId, Long receiverId);

    @Query("SELECT m FROM Message m WHERE m.receiver.id = :userId AND m.status = 'SENT' ORDER BY m.timestamp DESC")
    List<Message> findUnreadMessagesByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiver.id = :receiverId AND m.status = :status")
    Long countByReceiverIdAndStatus(@Param("receiverId") Long receiverId, @Param("status") Status status);

    @Query(value = "SELECT * FROM messages m WHERE " +
            "(m.sender_id = :userId1 AND m.receiver_id = :userId2) OR " +
            "(m.sender_id = :userId2 AND m.receiver_id = :userId1) " +
            "ORDER BY m.timestamp DESC LIMIT 1", nativeQuery = true)
    Message findLastMessageBetweenUsers(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    @Modifying
    @Transactional
    @Query("UPDATE Message m SET m.status = 'DELIVERED' WHERE m.sender.id = :senderId AND m.receiver.id = :receiverId AND m.status = 'SENT'")
    int markMessagesAsDelivered(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);

    // ✅ FIXED: Use native query for enum comparison
    @Modifying
    @Transactional
    @Query(value = "UPDATE messages SET status = 'SEEN' WHERE sender_id = :senderId AND receiver_id = :receiverId AND status != 'SEEN'", nativeQuery = true)
    int markMessagesAsSeen(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);

    // ✅ FIXED: Use native query for single message
    @Modifying
    @Transactional
    @Query(value = "UPDATE messages SET status = 'SEEN' WHERE id = :messageId AND receiver_id = :receiverId", nativeQuery = true)
    int markMessageAsSeen(@Param("messageId") Long messageId, @Param("receiverId") Long receiverId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Message m WHERE m.timestamp < :date")
    void deleteOldMessages(@Param("date") java.time.LocalDateTime date);
}