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

    private int normalizePage(int page) {
        return Math.max(page, 0);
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
                        @RequestParam(required = false) String auditStatus,
                        @RequestParam(required = false) String keyword,
                        @RequestParam(defaultValue = "0") int page, Model model) {
        getCurrentUser();
        User.UserRole roleFilter = null;
        User.AuditStatus auditFilter = null;
        try {
            if (role != null && !role.isEmpty()) roleFilter = User.UserRole.valueOf(role);
        } catch (IllegalArgumentException ignored) {}
        try {
            if (auditStatus != null && !auditStatus.isEmpty()) auditFilter = User.AuditStatus.valueOf(auditStatus);
        } catch (IllegalArgumentException ignored) {}
        Page<User> list = userService.searchUsers(roleFilter, auditFilter, keyword, PageRequest.of(normalizePage(page), 10));
        model.addAttribute("users", list);
        model.addAttribute("roleFilter", roleFilter == null ? null : roleFilter.name());
        model.addAttribute("auditFilter", auditFilter == null ? null : auditFilter.name());
        model.addAttribute("keyword", keyword);
        return "admin/users";
    }

    @GetMapping("/textbooks")
    public String textbooks(@RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page, Model model) {
        getCurrentUser();
        Textbook.TextbookStatus st = null;
        try {
            if (status != null && !status.isEmpty()) st = Textbook.TextbookStatus.valueOf(status);
        } catch (IllegalArgumentException ignored) {}
        Page<Textbook> list = textbookService.findByStatus(st, PageRequest.of(normalizePage(page), 10));
        model.addAttribute("textbooks", list);
        model.addAttribute("statusFilter", status);
        return "admin/textbooks";
    }

    @PostMapping("/users/{id}/audit")
    public String auditUser(@PathVariable Long id, @RequestParam String status,
                            @RequestParam(required = false) String remark,
                            @RequestParam(required = false) String role,
                            @RequestParam(required = false) String auditStatus,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Integer page,
                            HttpServletRequest request, RedirectAttributes ra) {
        User admin = getCurrentUser();
        try {
            User.AuditStatus target = User.AuditStatus.valueOf(status);
            userService.auditUser(id, target, remark);
            auditLogService.log(admin, "AUDIT_USER", "用户管理", "审核用户ID:" + id + " 结果:" + status, request);
            ra.addFlashAttribute("success", "用户审核完成");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", "无效的审核状态");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users" + buildUserQuery(role, auditStatus, keyword, page);
    }

    @PostMapping("/users/{id}/enabled")
    public String setUserEnabled(@PathVariable Long id, @RequestParam boolean enabled,
                                 @RequestParam(required = false) String role,
                                 @RequestParam(required = false) String auditStatus,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) Integer page,
                                 HttpServletRequest request, RedirectAttributes ra) {
        User admin = getCurrentUser();
        User target = userService.getById(id);
        if (target == null) {
            ra.addFlashAttribute("error", "用户不存在");
            return "redirect:/admin/users" + buildUserQuery(role, auditStatus, keyword, page);
        }
        if (target.getRole() == User.UserRole.ADMIN) {
            ra.addFlashAttribute("error", "不能禁用管理员账号");
            return "redirect:/admin/users" + buildUserQuery(role, auditStatus, keyword, page);
        }
        if (admin.getId().equals(id) && !enabled) {
            ra.addFlashAttribute("error", "不能禁用当前登录账号");
            return "redirect:/admin/users" + buildUserQuery(role, auditStatus, keyword, page);
        }
        try {
            userService.setEnabled(id, enabled);
            auditLogService.log(admin, "SET_USER_ENABLED", "用户管理",
                    "设置用户ID:" + id + " 启用状态:" + enabled, request);
            ra.addFlashAttribute("success", enabled ? "用户已启用" : "用户已禁用");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users" + buildUserQuery(role, auditStatus, keyword, page);
    }

    @PostMapping("/users/batch")
    public String batchUpdateUsers(@RequestParam String action,
                                   @RequestParam(required = false) List<Long> userIds,
                                   @RequestParam(required = false) String role,
                                   @RequestParam(required = false) String auditStatus,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) Integer page,
                                   HttpServletRequest request, RedirectAttributes ra) {
        User admin = getCurrentUser();
        if (userIds == null || userIds.isEmpty()) {
            ra.addFlashAttribute("error", "请至少选择一名用户");
            return "redirect:/admin/users" + buildUserQuery(role, auditStatus, keyword, page);
        }

        int success = 0;
        for (Long userId : userIds) {
            try {
                if ("approve".equalsIgnoreCase(action)) {
                    userService.auditUser(userId, User.AuditStatus.APPROVED, "批量审核通过");
                } else if ("reject".equalsIgnoreCase(action)) {
                    userService.auditUser(userId, User.AuditStatus.REJECTED, "批量审核拒绝");
                } else if ("enable".equalsIgnoreCase(action)) {
                    User target = userService.getById(userId);
                    if (target != null && target.getRole() != User.UserRole.ADMIN) {
                        userService.setEnabled(userId, true);
                    }
                } else if ("disable".equalsIgnoreCase(action)) {
                    User target = userService.getById(userId);
                    if (target != null && target.getRole() != User.UserRole.ADMIN && !admin.getId().equals(userId)) {
                        userService.setEnabled(userId, false);
                    }
                } else {
                    ra.addFlashAttribute("error", "无效批量操作");
                    return "redirect:/admin/users" + buildUserQuery(role, auditStatus, keyword, page);
                }
                success++;
            } catch (Exception ignored) {
            }
        }
        auditLogService.log(admin, "BATCH_USER_MANAGE", "用户管理",
                "批量操作:" + action + " 数量:" + success, request);
        ra.addFlashAttribute("success", "批量操作完成，成功处理 " + success + " 条记录");
        return "redirect:/admin/users" + buildUserQuery(role, auditStatus, keyword, page);
    }

    private String buildUserQuery(String role, String auditStatus, String keyword, Integer page) {
        StringBuilder sb = new StringBuilder();
        if (role != null && !role.isEmpty()) sb.append("role=").append(role);
        if (auditStatus != null && !auditStatus.isEmpty()) {
            if (sb.length() > 0) sb.append("&");
            sb.append("auditStatus=").append(auditStatus);
        }
        if (keyword != null && !keyword.isEmpty()) {
            if (sb.length() > 0) sb.append("&");
            sb.append("keyword=").append(keyword);
        }
        if (page != null && page >= 0) {
            if (sb.length() > 0) sb.append("&");
            sb.append("page=").append(page);
        }
        return sb.length() > 0 ? "?" + sb : "";
    }

    @PostMapping("/textbooks/{id}/audit")
    public String auditTextbook(@PathVariable Long id, @RequestParam String status, @RequestParam(required = false) String remark,
                                @RequestParam(required = false) String statusFilter,
                                @RequestParam(required = false) Integer page,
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
        return "redirect:/admin/textbooks" + buildTextbookAdminQuery(statusFilter, page);
    }

    private String buildTextbookAdminQuery(String status, Integer page) {
        StringBuilder sb = new StringBuilder();
        if (status != null && !status.isEmpty()) sb.append("status=").append(status);
        if (page != null && page >= 0) {
            if (sb.length() > 0) sb.append("&");
            sb.append("page=").append(page);
        }
        return sb.length() > 0 ? "?" + sb : "";
    }

    @GetMapping("/announcements")
    public String announcements(@RequestParam(defaultValue = "0") int page, Model model) {
        getCurrentUser();
        model.addAttribute("announcements", announcementService.listAll(PageRequest.of(normalizePage(page), 10)));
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
        model.addAttribute("logs", auditLogService.listAll(PageRequest.of(normalizePage(page), 20)));
        return "admin/logs";
    }
}
