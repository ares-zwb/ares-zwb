package com.campus.textbook.repository;

import com.campus.textbook.entity.Message;
import com.campus.textbook.entity.User;
import org.springframework.data.domain.Page;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE (m.sender = :user OR m.receiver = :user) ORDER BY m.createTime DESC")
    Page<Message> findByUser(@Param("user") User user, Pageable pageable);

    @Query("SELECT m FROM Message m WHERE (m.sender = :user OR m.receiver = :user) ORDER BY m.createTime DESC")
    List<Message> findRecentByUser(@Param("user") User user);

    @Query("SELECT m FROM Message m WHERE ((m.sender = :user1 AND m.receiver = :user2) OR (m.sender = :user2 AND m.receiver = :user1)) ORDER BY m.createTime ASC")
    List<Message> findConversationList(@Param("user1") User user1, @Param("user2") User user2);

    @Modifying
    @Query("UPDATE Message m SET m.read = true WHERE m.receiver = :receiver AND m.sender = :sender AND m.read = false")
    int markConversationAsRead(@Param("receiver") User receiver, @Param("sender") User sender);

    long countByReceiverAndRead(User receiver, Boolean read);
}
