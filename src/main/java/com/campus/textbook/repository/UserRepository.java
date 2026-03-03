package com.campus.textbook.repository;

import com.campus.textbook.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    Page<User> findByRole(User.UserRole role, Pageable pageable);

    Page<User> findByAuditStatus(User.AuditStatus status, Pageable pageable);

    Page<User> findByRoleAndAuditStatus(User.UserRole role, User.AuditStatus status, Pageable pageable);
}
