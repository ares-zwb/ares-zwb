package com.campus.textbook.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 登录后根据角色重定向
 */
@Controller
public class RedirectController {

    @GetMapping("/redirect")
    public String redirect(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return "redirect:/admin/textbooks";
        }
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STUDENT"))) {
            return "redirect:/student/dashboard";
        }
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_MERCHANT"))) {
            return "redirect:/merchant/dashboard";
        }
        return "redirect:/textbook/list";
    }
}
