package com.campus.textbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教材实体
 */
@Data
@Entity
@Table(name = "textbook", indexes = {
    @Index(name = "idx_textbook_name", columnList = "name"),
    @Index(name = "idx_textbook_status", columnList = "status"),
    @Index(name = "idx_textbook_seller", columnList = "seller_id")
})
public class Textbook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 100)
    private String author;

    @Column(length = 100)
    private String publisher;

    @Column(length = 50)
    private String isbn;

    /** 教材分类：专业课、公共课、考研、四六级等 */
    @Column(length = 50)
    private String category;

    /** 成色：全新、九五新、九成新、八成新等 */
    @Column(name = "`condition`", length = 20)
    private String condition;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(columnDefinition = "int default 1")
    private Integer quantity = 1;

    @Column(length = 1000)
    private String description;

    @Column(length = 500)
    private String coverImage;

    /** 卖家：学生或商家 */
    @ManyToOne
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    /** 关联店铺（商家发布时） */
    @ManyToOne
    @JoinColumn(name = "store_id")
    private Store store;

    /** 审核状态 */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TextbookStatus status = TextbookStatus.APPROVED;

    @Column(length = 500)
    private String auditRemark;

    @Column(nullable = false)
    private LocalDateTime createTime = LocalDateTime.now();

    private LocalDateTime updateTime;

    public enum TextbookStatus {
        PENDING,   // 待审核
        APPROVED,  // 已上架
        REJECTED,  // 已拒绝
        SOLD_OUT   // 已售罄
    }
}
