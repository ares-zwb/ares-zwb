package com.campus.textbook.controller;

import com.campus.textbook.entity.*;
import com.campus.textbook.repository.UserRepository;
import com.campus.textbook.service.*;
import com.campus.textbook.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final TextbookService textbookService;
    private final OrderService orderService;
    private final AnnouncementService announcementService;
    private final AuditLogService auditLogService;
    private final com.campus.textbook.repository.OrderRepository orderRepository;
    private final com.campus.textbook.repository.TextbookRepository textbookRepository;

    public AdminController(UserRepository userRepository, UserService userService,
                           TextbookService textbookService, OrderService orderService,
                           AnnouncementService announcementService, AuditLogService auditLogService,
                           com.campus.textbook.repository.OrderRepository orderRepository,
                           com.campus.textbook.repository.TextbookRepository textbookRepository) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.textbookService = textbookService;
        this.orderService = orderService;
        this.announcementService = announcementService;
        this.auditLogService = auditLogService;
        this.orderRepository = orderRepository;
        this.textbookRepository = textbookRepository;
    }

    private User getCurrentUser() {
        User u = SecurityUtils.getCurrentUser(userRepository);
        if (u == null) throw new RuntimeException("请先登录");
        if (u.getRole() != User.UserRole.ADMIN) throw new RuntimeException("无权限");
        return u;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        getCurrentUser();
        long userCount = userRepository.count();
        long textbookCount = textbookRepository.count();
        long orderCount = orderRepository.count();
        model.addAttribute("userCount", userCount);
        model.addAttribute("textbookCount", textbookCount);
        model.addAttribute("orderCount", orderCount);
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String role,
                        @RequestParam(defaultValue = "0") int page, Model model) {
        getCurrentUser();
        Page<User> list;
        if (role != null && !role.isEmpty()) {
            try {
                User.UserRole r = User.UserRole.valueOf(role);
                list = userService.findByRole(r, PageRequest.of(page, 10));
            } catch (IllegalArgumentException e) {
                list = userService.findAll(PageRequest.of(page, 10));
            }
        } else {
            list = userService.findAll(PageRequest.of(page, 10));
        }
        model.addAttribute("users", list);
        model.addAttribute("roleFilter", role);
        return "admin/users";
    }

    @GetMapping("/textbooks")
    public String textbooks(@RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page, Model model) {
        getCurrentUser();
        Textbook.TextbookStatus st = null;
        try {
            if (status != null && !status.isEmpty()) st = Textbook.TextbookStatus.valueOf(status);
        } catch (IllegalArgumentException ignored) {}
        Page<Textbook> list = textbookService.findByStatus(st, PageRequest.of(page, 10));
        model.addAttribute("textbooks", list);
        model.addAttribute("statusFilter", status);
        return "admin/textbooks";
    }

    @PostMapping("/textbooks/{id}/audit")
    public String auditTextbook(@PathVariable Long id, @RequestParam String status, @RequestParam(required = false) String remark,
                                HttpServletRequest request, RedirectAttributes ra) {
        User admin = getCurrentUser();
        try {
            var textbookStatus = Textbook.TextbookStatus.valueOf(status);
            textbookService.audit(id, textbookStatus, remark);
            auditLogService.log(admin, "AUDIT_TEXTBOOK", "教材审核", "审核教材ID:" + id + " 结果:" + status, request);
            ra.addFlashAttribute("success", "审核完成");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", "无效的审核状态");
        }
        return "redirect:/admin/textbooks";
    }

    @GetMapping("/announcements")
    public String announcements(@RequestParam(defaultValue = "0") int page, Model model) {
        getCurrentUser();
        model.addAttribute("announcements", announcementService.listAll(PageRequest.of(page, 10)));
        return "admin/announcements";
    }

    @GetMapping("/announcements/new")
    public String newAnnouncement(Model model) {
        model.addAttribute("user", getCurrentUser());
        return "admin/announcement-form";
    }

    @PostMapping("/announcements")
    public String createAnnouncement(@RequestParam String title, @RequestParam String content,
                                     @RequestParam(required = false) Boolean top, HttpServletRequest request, RedirectAttributes ra) {
        User admin = getCurrentUser();
        announcementService.create(admin, title, content, top);
        auditLogService.log(admin, "CREATE_ANNOUNCEMENT", "公告管理", "创建公告:" + title, request);
        ra.addFlashAttribute("success", "公告已创建");
        return "redirect:/admin/announcements";
    }

    @PostMapping("/announcements/{id}/publish")
    public String publishAnnouncement(@PathVariable Long id, HttpServletRequest request, RedirectAttributes ra) {
        User admin = getCurrentUser();
        announcementService.publish(id);
        auditLogService.log(admin, "PUBLISH_ANNOUNCEMENT", "公告管理", "发布公告ID:" + id, request);
        ra.addFlashAttribute("success", "公告已发布");
        return "redirect:/admin/announcements";
    }

    @GetMapping("/announcements/{id}/edit")
    public String editAnnouncementForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        getCurrentUser();
        var announcement = announcementService.getById(id);
        if (announcement == null) {
            ra.addFlashAttribute("error", "公告不存在");
            return "redirect:/admin/announcements";
        }
        model.addAttribute("announcement", announcement);
        return "admin/announcement-edit";
    }

    @PostMapping("/announcements/{id}/edit")
    public String updateAnnouncement(@PathVariable Long id, @RequestParam String title, @RequestParam String content,
                                    @RequestParam(required = false) Boolean top, HttpServletRequest request, RedirectAttributes ra) {
        User admin = getCurrentUser();
        announcementService.update(id, title, content, top);
        auditLogService.log(admin, "UPDATE_ANNOUNCEMENT", "公告管理", "编辑公告ID:" + id, request);
        ra.addFlashAttribute("success", "公告已更新");
        return "redirect:/admin/announcements";
    }

    @PostMapping("/announcements/{id}/delete")
    public String deleteAnnouncement(@PathVariable Long id, HttpServletRequest request, RedirectAttributes ra) {
        User admin = getCurrentUser();
        announcementService.delete(id);
        auditLogService.log(admin, "DELETE_ANNOUNCEMENT", "公告管理", "删除公告ID:" + id, request);
        ra.addFlashAttribute("success", "公告已删除");
        return "redirect:/admin/announcements";
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        getCurrentUser();
        long userCount = userRepository.count();
        long textbookCount = textbookRepository.count();
        long orderCount = orderRepository.count();
        List<Order> recentOrders = orderRepository.findByCreateTimeBetween(
                LocalDateTime.now().minusDays(30), LocalDateTime.now());
        double totalAmount = recentOrders.stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.COMPLETED)
                .mapToDouble(o -> o.getTotalAmount().doubleValue())
                .sum();
        model.addAttribute("userCount", userCount);
        model.addAttribute("textbookCount", textbookCount);
        model.addAttribute("orderCount", orderCount);
        model.addAttribute("totalRevenue", totalAmount);
        return "admin/statistics";
    }

    @GetMapping("/logs")
    public String logs(@RequestParam(defaultValue = "0") int page, Model model) {
        getCurrentUser();
        model.addAttribute("logs", auditLogService.listAll(PageRequest.of(page, 20)));
        return "admin/logs";
    }
}
