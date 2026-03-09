package com.campus.textbook.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站内消息实体，支持买卖双方围绕教材沟通。
 */
@Data
@Entity
@Table(name = "message", indexes = {
        @Index(name = "idx_message_sender", columnList = "sender_id"),
        @Index(name = "idx_message_receiver", columnList = "receiver_id"),
        @Index(name = "idx_message_related", columnList = "related_textbook_id")
})
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @Column(nullable = false, length = 2000)
    private String content;

    /** 关联教材（咨询具体教材时使用） */
    @ManyToOne
    @JoinColumn(name = "related_textbook_id")
    private Textbook relatedTextbook;

    /** 是否已读 */
    @Column(name = "is_read")
    private Boolean read = false;

    @Column(nullable = false)
    private LocalDateTime createTime = LocalDateTime.now();
}
