package com.campus.textbook.config;

import com.campus.textbook.entity.User;
import com.campus.textbook.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 初始化管理员账号（如不存在）
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRealName("系统管理员");
            admin.setRole(User.UserRole.ADMIN);
            admin.setAuditStatus(User.AuditStatus.APPROVED);
            admin.setEnabled(true);
            userRepository.save(admin);
            System.out.println("已创建默认管理员账号: admin / admin123");
        }
    }
}
