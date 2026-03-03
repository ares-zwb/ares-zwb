package com.campus.textbook.service;

import com.campus.textbook.entity.User;
import com.campus.textbook.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String username, String password, User.UserRole role, String realName, String phone, String email, String studentNo) {
        if (role == User.UserRole.ADMIN) {
            throw new RuntimeException("不允许注册管理员账号");
        }
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setStudentNo(studentNo);
        user.setEnabled(true);
        // 学生、商家注册后直接视为已审核通过
        user.setAuditStatus(User.AuditStatus.APPROVED);
        return userRepository.save(user);
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public User getById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Transactional
    public User updateProfile(Long userId, String realName, String phone, String email, String avatar) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (realName != null) user.setRealName(realName);
        if (phone != null) user.setPhone(phone);
        if (email != null) user.setEmail(email);
        if (avatar != null) user.setAvatar(avatar);
        user.setUpdateTime(java.time.LocalDateTime.now());
        return userRepository.save(user);
    }

    @Transactional
    public User auditUser(Long userId, User.AuditStatus status, String remark) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setAuditStatus(status);
        user.setAuditRemark(remark);
        user.setUpdateTime(java.time.LocalDateTime.now());
        return userRepository.save(user);
    }

    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Page<User> findByRole(User.UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }

    public Page<User> findByAuditStatus(User.AuditStatus status, Pageable pageable) {
        return userRepository.findByAuditStatus(status, pageable);
    }

    public Page<User> findByRoleAndAuditStatus(User.UserRole role, User.AuditStatus status, Pageable pageable) {
        return userRepository.findByRoleAndAuditStatus(role, status, pageable);
    }
}
