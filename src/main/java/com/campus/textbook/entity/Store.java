package com.campus.textbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 店铺实体 - 商家店铺信息
 */
@Data
@Entity
@Table(name = "store")
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "merchant_id", nullable = false, unique = true)
    private User merchant;

    @Column(nullable = false, length = 100)
    private String storeName;

    @Column(length = 500)
    private String description;

    @Column(length = 200)
    private String address;

    @Column(length = 20)
    private String contactPhone;

    @Column(length = 500)
    private String logo;

    @Column(nullable = false)
    private LocalDateTime createTime = LocalDateTime.now();

    private LocalDateTime updateTime;
}
