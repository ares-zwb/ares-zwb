package com.campus.textbook.security;

import com.campus.textbook.entity.User;
import com.campus.textbook.repository.UserRepository;
import com.campus.textbook.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class LoginAuditHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public LoginAuditHandler(UserRepository userRepository, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws jakarta.servlet.ServletException, java.io.IOException {
        String target = "/redirect";
        try {
            User user = userRepository.findByUsername(authentication.getName()).orElse(null);
            if (user != null) {
                try {
                    auditLogService.log(user, "LOGIN", "登录", "用户登录成功", request);
                } catch (Exception ignored) {
                }

                if (user.getRole() == User.UserRole.ADMIN) {
                    target = "/admin/textbooks";
                } else if (user.getRole() == User.UserRole.STUDENT) {
                    target = "/student/dashboard";
                } else if (user.getRole() == User.UserRole.MERCHANT) {
                    target = "/merchant/dashboard";
                }
            } else if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
                target = "/admin/textbooks";
            } else if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STUDENT"))) {
                target = "/student/dashboard";
            } else if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_MERCHANT"))) {
                target = "/merchant/dashboard";
            }
        } catch (Exception ignored) {
        }

        response.sendRedirect(request.getContextPath() + target);
    }
}