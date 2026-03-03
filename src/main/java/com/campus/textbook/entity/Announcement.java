package com.campus.textbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统公告实体
 */
@Data
@Entity
@Table(name = "announcement", indexes = {
    @Index(name = "idx_announcement_status", columnList = "status")
})
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    /** 是否置顶 */
    private Boolean top = false;

    /** 状态：DRAFT-草稿, PUBLISHED-已发布 */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AnnouncementStatus status = AnnouncementStatus.DRAFT;

    @ManyToOne
    @JoinColumn(name = "creator_id")
    private User creator;

    @Column(nullable = false)
    private LocalDateTime createTime = LocalDateTime.now();

    private LocalDateTime publishTime;

    private LocalDateTime updateTime;

    public enum AnnouncementStatus {
        DRAFT,
        PUBLISHED
    }
}
