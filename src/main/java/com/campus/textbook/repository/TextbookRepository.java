package com.campus.textbook.repository;

import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TextbookRepository extends JpaRepository<Textbook, Long>, JpaSpecificationExecutor<Textbook> {

    Page<Textbook> findByStatus(Textbook.TextbookStatus status, Pageable pageable);

    Page<Textbook> findBySeller(User seller, Pageable pageable);

    Page<Textbook> findBySellerAndStatus(User seller, Textbook.TextbookStatus status, Pageable pageable);

    List<Textbook> findByStatusAndQuantityLessThanEqual(Textbook.TextbookStatus status, Integer quantity);

    @Query("SELECT t FROM Textbook t WHERE t.status = :status AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.category) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Textbook> searchByKeyword(@Param("keyword") String keyword, @Param("status") Textbook.TextbookStatus status, Pageable pageable);

    long countBySellerAndStatus(User seller, Textbook.TextbookStatus status);

    long countByStatus(Textbook.TextbookStatus status);

    List<Textbook> findByStatus(Textbook.TextbookStatus status);
}
