package com.campus.textbook.controller;

import com.campus.textbook.entity.Textbook;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminControllerTextbookBatchTest {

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
    void batchAuditTextbooks_shouldApplyResolvedSelectionAcrossPages() {
        when(textbookService.resolveSelectedTextbookIds(
                eq(Textbook.TextbookStatus.PENDING),
                eq(true),
                isNull(),
                eq(List.of(7L))
        )).thenReturn(List.of(2L, 3L));

        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();
        String view = adminController.batchAuditTextbooks(
                "approve",
                true,
                null,
                List.of(7L),
                "PENDING",
                2,
                request,
                redirectAttributes
        );

        assertThat(view).isEqualTo("redirect:/admin/textbooks?status=PENDING&page=2");
        assertThat(redirectAttributes.getFlashAttributes()).containsKey("success");
        assertThat(redirectAttributes.getFlashAttributes().get("selectionReset")).isEqualTo(Boolean.TRUE);
        verify(textbookService).audit(2L, Textbook.TextbookStatus.APPROVED, "批量审核通过");
        verify(textbookService).audit(3L, Textbook.TextbookStatus.APPROVED, "批量审核通过");
        verify(auditLogService).log(eq(adminUser), eq("BATCH_AUDIT_TEXTBOOK"), eq("教材审核"), eq("批量操作:approve 数量:2"), eq(request));
    }
}
