package com.campus.textbook.security;

import com.campus.textbook.entity.User;
import com.campus.textbook.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new UsernameNotFoundException("账号已被禁用");
        }

        if (user.getRole() != User.UserRole.ADMIN) {
            if (user.getAuditStatus() == User.AuditStatus.PENDING) {
                throw new UsernameNotFoundException("账号正在审核中，请等待管理员审核");
            }
            if (user.getAuditStatus() == User.AuditStatus.REJECTED) {
                throw new UsernameNotFoundException("账号审核未通过，请联系管理员");
            }
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}
