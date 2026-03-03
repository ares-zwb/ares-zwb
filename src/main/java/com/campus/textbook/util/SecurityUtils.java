package com.campus.textbook.util;

import com.campus.textbook.entity.User;
import com.campus.textbook.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    public static String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()) 
                ? auth.getName() : null;
    }

    public static User getCurrentUser(UserRepository userRepository) {
        String username = getCurrentUsername();
        return username != null ? userRepository.findByUsername(username).orElse(null) : null;
    }
}
