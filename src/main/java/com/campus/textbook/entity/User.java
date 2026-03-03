package com.campus.textbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体 - 支持学生、商家、管理员三种角色
 */
@Data
@Entity
@Table(name = "sys_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(length = 50)
    private String realName;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    /** 审核状态：PENDING-待审核, APPROVED-已通过, REJECTED-已拒绝 */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AuditStatus auditStatus = AuditStatus.PENDING;

    /** 审核备注 */
    @Column(length = 500)
    private String auditRemark;

    @Column(length = 500)
    private String avatar;

    /** 学号/工号（学生或商家） */
    @Column(length = 30)
    private String studentNo;

    @Column(nullable = false)
    private LocalDateTime createTime = LocalDateTime.now();

    private LocalDateTime updateTime;

    /** 是否启用 */
    private Boolean enabled = true;

    public enum UserRole {
        STUDENT,   // 学生
        MERCHANT,  // 商家
        ADMIN      // 管理员
    }

    public enum AuditStatus {
        PENDING,   // 待审核
        APPROVED,  // 已通过
        REJECTED   // 已拒绝
    }
}
