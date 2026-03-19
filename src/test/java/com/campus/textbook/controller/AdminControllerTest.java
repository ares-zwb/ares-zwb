package com.campus.textbook.controller;

import com.campus.textbook.entity.User;
import com.campus.textbook.repository.OrderRepository;
import com.campus.textbook.repository.TextbookRepository;
import com.campus.textbook.repository.UserRepository;
import com.campus.textbook.service.AnnouncementService;
import com.campus.textbook.service.AuditLogService;
import com.campus.textbook.service.OrderService;
import com.campus.textbook.service.TextbookService;
import com.campus.textbook.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private TextbookService textbookService;

    @Mock
    private OrderService orderService;

    @Mock
    private AnnouncementService announcementService;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private TextbookRepository textbookRepository;

    @Mock
    private HttpServletRequest request;

    private AdminController adminController;
    private User adminUser;

    @BeforeEach
    void setUp() {
        adminController = new AdminController(
                userRepository,
                userService,
                textbookService,
                orderService,
                announcementService,
                auditLogService,
                orderRepository,
                textbookRepository
        );

        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setRole(User.UserRole.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "password", List.of())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void setUserEnabled_shouldKeepFiltersAndResetSelection() {
        User target = new User();
        target.setId(2L);
        target.setRole(User.UserRole.STUDENT);
        when(userService.getById(2L)).thenReturn(target);

        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();
        String view = adminController.setUserEnabled(
                2L,
                false,
                "STUDENT",
                "APPROVED",
                "zhang san",
                1,
                request,
                redirectAttributes
        );

        assertThat(view).isEqualTo("redirect:/admin/users?role=STUDENT&auditStatus=APPROVED&keyword=zhang%20san&page=1");
        assertThat(redirectAttributes.getFlashAttributes()).containsKey("success");
        assertThat(redirectAttributes.getFlashAttributes().get("selectionReset")).isEqualTo(Boolean.TRUE);
        verify(userService).setEnabled(2L, false);
    }

    @Test
    void batchUpdateUsers_shouldApplyResolvedSelectionAcrossPages() {
        User student = new User();
        student.setId(2L);
        student.setRole(User.UserRole.STUDENT);
        User adminTarget = new User();
        adminTarget.setId(9L);
        adminTarget.setRole(User.UserRole.ADMIN);

        when(userService.resolveSelectedUserIds(
                eq(User.UserRole.STUDENT),
                eq(User.AuditStatus.PENDING),
                eq("alice"),
                eq(true),
                isNull(),
                eq(List.of(9L))
        )).thenReturn(List.of(2L, 9L));
        when(userService.getById(2L)).thenReturn(student);
        when(userService.getById(9L)).thenReturn(adminTarget);

        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();
        String view = adminController.batchUpdateUsers(
                "disable",
                true,
                null,
                List.of(9L),
                "STUDENT",
                "PENDING",
                "alice",
                0,
                request,
                redirectAttributes
        );

        assertThat(view).isEqualTo("redirect:/admin/users?role=STUDENT&auditStatus=PENDING&keyword=alice&page=0");
        assertThat(redirectAttributes.getFlashAttributes()).containsKey("success");
        assertThat(redirectAttributes.getFlashAttributes().get("selectionReset")).isEqualTo(Boolean.TRUE);
        verify(userService).setEnabled(2L, false);
        verify(userService, never()).setEnabled(9L, false);
        verify(auditLogService).log(eq(adminUser), eq("BATCH_USER_MANAGE"), anyString(), anyString(), eq(request));
    }

    @Test
    void deleteOrder_shouldKeepFiltersAndLogAction() {
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String view = adminController.deleteOrder(
                12L,
                "PAID",
                2,
                request,
                redirectAttributes
        );

        assertThat(view).isEqualTo("redirect:/admin/orders?status=PAID&page=2");
        assertThat(redirectAttributes.getFlashAttributes()).containsKey("success");
        verify(orderService).deleteByAdmin(12L);
        verify(auditLogService).log(eq(adminUser), eq("DELETE_ORDER"), anyString(), anyString(), eq(request));
    }
}