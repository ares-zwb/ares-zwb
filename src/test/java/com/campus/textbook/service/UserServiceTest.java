package com.campus.textbook.service;

import com.campus.textbook.entity.User;
import com.campus.textbook.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
                "Test Student",
                "13800000000",
                "s@demo.com",
                "20230001"
        );

        assertThat(created.getAuditStatus()).isEqualTo(User.AuditStatus.PENDING);
        assertThat(created.getPassword()).isEqualTo("ENCODED");
    }

    @Test
    void resolveSelectedUserIds_shouldReturnDeduplicatedIncludedIds_whenNotSelectAll() {
        List<Long> selectedIds = userService.resolveSelectedUserIds(
                User.UserRole.STUDENT,
                User.AuditStatus.APPROVED,
                "alice",
                false,
                Arrays.asList(5L, 5L, 8L, null),
                List.of(2L)
        );

        assertThat(selectedIds).containsExactly(5L, 8L);
    }

    @Test
    void resolveSelectedUserIds_shouldLoadFilteredUsers_whenSelectAll() {
        User first = new User();
        first.setId(11L);
        User second = new User();
        second.setId(15L);
        when(userRepository.findAll(any(Specification.class), eq(Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(List.of(first, second));

        List<Long> selectedIds = userService.resolveSelectedUserIds(
                User.UserRole.MERCHANT,
                User.AuditStatus.PENDING,
                "book",
                true,
                List.of(1L),
                List.of(99L)
        );

        assertThat(selectedIds).containsExactly(11L, 15L);
    }
}
