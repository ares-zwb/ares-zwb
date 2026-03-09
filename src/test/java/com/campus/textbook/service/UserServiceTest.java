package com.campus.textbook.service;

import com.campus.textbook.entity.User;
import com.campus.textbook.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_shouldSetPendingAuditStatus_forNonAdminUsers() {
        when(userRepository.existsByUsername("new_student")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User created = userService.register(
                "new_student",
                "pass123",
                User.UserRole.STUDENT,
                "测试学生",
                "13800000000",
                "s@demo.com",
                "20230001"
        );

        assertThat(created.getAuditStatus()).isEqualTo(User.AuditStatus.PENDING);
        assertThat(created.getPassword()).isEqualTo("ENCODED");
    }
}
