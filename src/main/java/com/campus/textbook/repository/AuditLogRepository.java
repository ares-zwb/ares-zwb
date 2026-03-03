package com.campus.textbook.repository;

import com.campus.textbook.entity.AuditLog;
import com.campus.textbook.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByUserOrderByCreateTimeDesc(User user, Pageable pageable);

    Page<AuditLog> findAllByOrderByCreateTimeDesc(Pageable pageable);
}
