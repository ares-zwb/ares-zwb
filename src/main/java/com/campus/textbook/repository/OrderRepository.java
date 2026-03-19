package com.campus.textbook.repository;

import com.campus.textbook.entity.Order;
import com.campus.textbook.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    Page<Order> findByBuyer(User buyer, Pageable pageable);

    Page<Order> findBySeller(User seller, Pageable pageable);

    Page<Order> findAllByStatus(Order.OrderStatus status, Pageable pageable);

    Page<Order> findByBuyerAndStatus(User buyer, Order.OrderStatus status, Pageable pageable);

    Page<Order> findBySellerAndStatus(User seller, Order.OrderStatus status, Pageable pageable);

    long countByBuyer(User buyer);

    long countBySeller(User seller);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.seller = :seller AND o.status = :status")
    BigDecimal sumAmountBySellerAndStatus(@Param("seller") User seller, @Param("status") Order.OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.createTime BETWEEN :start AND :end")
    List<Order> findByCreateTimeBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT o FROM Order o WHERE o.seller = :seller AND o.status = :status AND o.completeTime BETWEEN :start AND :end ORDER BY o.completeTime DESC")
    List<Order> findBySellerAndStatusAndCompleteTimeBetween(@Param("seller") User seller, @Param("status") Order.OrderStatus status,
                                                            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.seller = :seller AND o.status = :status AND o.completeTime BETWEEN :start AND :end")
    BigDecimal sumAmountBySellerAndStatusAndCompleteTimeBetween(@Param("seller") User seller, @Param("status") Order.OrderStatus status,
                                                                 @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("""
            SELECT DISTINCT o
            FROM Order o
            LEFT JOIN FETCH o.items items
            LEFT JOIN FETCH items.textbook
            WHERE o.id IN :orderIds
            """)
    List<Order> findAllWithItemsByIdIn(@Param("orderIds") List<Long> orderIds);
}
