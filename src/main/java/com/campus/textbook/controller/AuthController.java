package com.campus.textbook.controller;

import com.campus.textbook.entity.User;
import com.campus.textbook.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register/student")
    public String registerStudentForm(Model model) {
        model.addAttribute("role", User.UserRole.STUDENT);
        model.addAttribute("roleName", "学生");
        return "register";
    }

    @GetMapping("/register/merchant")
    public String registerMerchantForm(Model model) {
        model.addAttribute("role", User.UserRole.MERCHANT);
        model.addAttribute("roleName", "商家");
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam User.UserRole role,
                           @RequestParam(required = false) String realName,
                           @RequestParam(required = false) String phone,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String studentNo,
                           Model model) {
        if (role == User.UserRole.ADMIN) {
            model.addAttribute("error", "不允许注册管理员账号");
            model.addAttribute("role", User.UserRole.STUDENT);
            model.addAttribute("roleName", "学生");
            return "register";
        }
        try {
            userService.register(username, password, role, realName, phone, email, studentNo);
            model.addAttribute("success", "注册成功，请等待管理员审核");
            return "login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("role", role);
            model.addAttribute("roleName", role == User.UserRole.STUDENT ? "学生" : "商家");
            return "register";
        }
    }
}
