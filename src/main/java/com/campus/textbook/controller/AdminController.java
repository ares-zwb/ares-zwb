package com.campus.textbook.controller;

import com.campus.textbook.entity.Announcement;
import com.campus.textbook.entity.Order;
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
import com.campus.textbook.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private final OrderRepository orderRepository;
    private final TextbookRepository textbookRepository;

    public AdminController(UserRepository userRepository, UserService userService,
                           TextbookService textbookService, OrderService orderService,
                           AnnouncementService announcementService, AuditLogService auditLogService,
                           OrderRepository orderRepository, TextbookRepository textbookRepository) {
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

    private User.UserRole parseRole(String role) {
        try {
            return role != null && !role.isEmpty() ? User.UserRole.valueOf(role) : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private User.AuditStatus parseAuditStatus(String auditStatus) {
        try {
            return auditStatus != null && !auditStatus.isEmpty() ? User.AuditStatus.valueOf(auditStatus) : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private Textbook.TextbookStatus parseTextbookStatus(String status) {
        try {
            return status != null && !status.isEmpty() ? Textbook.TextbookStatus.valueOf(status) : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private Order.OrderStatus parseOrderStatus(String status) {
        try {
            return status != null && !status.isEmpty() ? Order.OrderStatus.valueOf(status) : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private User getCurrentUser() {
        User user = SecurityUtils.getCurrentUser(userRepository);
        if (user == null) {
            throw new RuntimeException("请先登录");
        }
        if (user.getRole() != User.UserRole.ADMIN) {
            throw new RuntimeException("无权限访问后台");
        }
        return user;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        getCurrentUser();
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("textbookCount", textbookRepository.count());
        model.addAttribute("orderCount", orderRepository.count());
        model.addAttribute("approvedTextbookCount", textbookRepository.countByStatus(Textbook.TextbookStatus.APPROVED));
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String role,
                        @RequestParam(required = false) String auditStatus,
                        @RequestParam(required = false) String keyword,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        getCurrentUser();
        User.UserRole roleFilter = parseRole(role);
        User.AuditStatus auditFilter = parseAuditStatus(auditStatus);
        Page<User> list = userService.searchUsers(roleFilter, auditFilter, keyword, PageRequest.of(normalizePage(page), 10));
        model.addAttribute("users", list);
        model.addAttribute("roleFilter", roleFilter == null ? null : roleFilter.name());
        model.addAttribute("auditFilter", auditFilter == null ? null : auditFilter.name());
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        return "admin/users";
    }

    @GetMapping("/textbooks")
    public String textbooks(@RequestParam(required = false) String status,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        getCurrentUser();
        Textbook.TextbookStatus statusFilter = parseTextbookStatus(status);
        Page<Textbook> list = textbookService.findByStatus(statusFilter, PageRequest.of(normalizePage(page), 10));
        model.addAttribute("textbooks", list);
        model.addAttribute("statusFilter", status);
        return "admin/textbooks";
    }

    @GetMapping("/orders")
    public String orders(@RequestParam(required = false) String status,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        getCurrentUser();
        Order.OrderStatus statusFilter = parseOrderStatus(status);
        Page<Order> list = orderService.findAdminOrders(statusFilter, PageRequest.of(normalizePage(page), 10));
        model.addAttribute("orders", list);
        model.addAttribute("statusFilter", statusFilter == null ? null : statusFilter.name());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/delete")
    public String deleteOrder(@PathVariable Long id,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false) Integer page,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        try {
            orderService.deleteByAdmin(id);
            auditLogService.log(admin, "DELETE_ORDER", "订单管理", "删除订单ID:" + id, request);
            redirectAttributes.addFlashAttribute("success", "订单已删除");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return buildOrderRedirect(status, page);
    }

    @PostMapping("/users/{id}/audit")
    public String auditUser(@PathVariable Long id,
                            @RequestParam String status,
                            @RequestParam(required = false) String remark,
                            @RequestParam(required = false) String role,
                            @RequestParam(required = false) String auditStatus,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Integer page,
                            HttpServletRequest request,
                            RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        try {
            User.AuditStatus target = User.AuditStatus.valueOf(status);
            String finalRemark = remark;
            if (target == User.AuditStatus.REJECTED && (remark == null || remark.isBlank())) {
                finalRemark = "管理员审核拒绝";
            }
            userService.auditUser(id, target, finalRemark);
            auditLogService.log(admin, "AUDIT_USER", "用户管理", "审核用户ID:" + id + " 结果:" + status, request);
            redirectAttributes.addFlashAttribute("success", "用户审核已更新");
            redirectAttributes.addFlashAttribute("selectionReset", true);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "无效的审核状态");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return buildUserRedirect(role, auditStatus, keyword, page);
    }

    @PostMapping("/users/{id}/enabled")
    public String setUserEnabled(@PathVariable Long id,
                                 @RequestParam boolean enabled,
                                 @RequestParam(required = false) String role,
                                 @RequestParam(required = false) String auditStatus,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) Integer page,
                                 HttpServletRequest request,
                                 RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        User target = userService.getById(id);
        if (target == null) {
            redirectAttributes.addFlashAttribute("error", "用户不存在");
            return buildUserRedirect(role, auditStatus, keyword, page);
        }
        if (target.getRole() == User.UserRole.ADMIN) {
            redirectAttributes.addFlashAttribute("error", "不能修改管理员账号状态");
            return buildUserRedirect(role, auditStatus, keyword, page);
        }
        if (admin.getId().equals(id) && !enabled) {
            redirectAttributes.addFlashAttribute("error", "不能禁用当前登录账号");
            return buildUserRedirect(role, auditStatus, keyword, page);
        }
        try {
            userService.setEnabled(id, enabled);
            auditLogService.log(admin, "SET_USER_ENABLED", "用户管理", "设置用户ID:" + id + " 启用状态:" + enabled, request);
            redirectAttributes.addFlashAttribute("success", enabled ? "用户已启用" : "用户已禁用");
            redirectAttributes.addFlashAttribute("selectionReset", true);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return buildUserRedirect(role, auditStatus, keyword, page);
    }

    @PostMapping("/users/batch")
    public String batchUpdateUsers(@RequestParam String action,
                                   @RequestParam(defaultValue = "false") boolean selectAll,
                                   @RequestParam(required = false) List<Long> includedIds,
                                   @RequestParam(required = false) List<Long> excludedIds,
                                   @RequestParam(required = false) String role,
                                   @RequestParam(required = false) String auditStatus,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) Integer page,
                                   HttpServletRequest request,
                                   RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        User.UserRole roleFilter = parseRole(role);
        User.AuditStatus auditFilter = parseAuditStatus(auditStatus);
        List<Long> targetUserIds = userService.resolveSelectedUserIds(roleFilter, auditFilter, keyword, selectAll, includedIds, excludedIds);
        if (targetUserIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "请至少选择一名用户");
            return buildUserRedirect(role, auditStatus, keyword, page);
        }

        int success = 0;
        List<String> skippedReasons = new ArrayList<>();
        for (Long userId : targetUserIds) {
            try {
                if ("approve".equalsIgnoreCase(action)) {
                    userService.auditUser(userId, User.AuditStatus.APPROVED, "批量审核通过");
                } else if ("reject".equalsIgnoreCase(action)) {
                    userService.auditUser(userId, User.AuditStatus.REJECTED, "批量审核拒绝");
                } else if ("enable".equalsIgnoreCase(action)) {
                    User target = userService.getById(userId);
                    if (target == null || target.getRole() == User.UserRole.ADMIN) {
                        skippedReasons.add("管理员账号不会被批量启用/禁用");
                        continue;
                    }
                    userService.setEnabled(userId, true);
                } else if ("disable".equalsIgnoreCase(action)) {
                    User target = userService.getById(userId);
                    if (target == null || target.getRole() == User.UserRole.ADMIN) {
                        skippedReasons.add("管理员账号不会被批量启用/禁用");
                        continue;
                    }
                    if (admin.getId().equals(userId)) {
                        skippedReasons.add("当前登录账号不会被批量禁用");
                        continue;
                    }
                    userService.setEnabled(userId, false);
                } else {
                    redirectAttributes.addFlashAttribute("error", "无效批量操作");
                    return buildUserRedirect(role, auditStatus, keyword, page);
                }
                success++;
            } catch (Exception e) {
                skippedReasons.add(e.getMessage());
            }
        }

        auditLogService.log(admin, "BATCH_USER_MANAGE", "用户管理", "批量操作:" + action + " 数量:" + success, request);
        if (success == 0) {
            redirectAttributes.addFlashAttribute("error", "批量操作未成功执行，请检查所选用户状态");
        } else if (skippedReasons.isEmpty()) {
            redirectAttributes.addFlashAttribute("success", "批量操作完成，成功处理 " + success + " 条记录");
        } else {
            redirectAttributes.addFlashAttribute("success", "批量操作完成，成功处理 " + success + " 条记录，部分用户已自动跳过");
        }
        redirectAttributes.addFlashAttribute("selectionReset", true);
        return buildUserRedirect(role, auditStatus, keyword, page);
    }

    private String buildUserRedirect(String role, String auditStatus, String keyword, Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/admin/users");
        if (role != null && !role.isEmpty()) {
            builder.queryParam("role", role);
        }
        if (auditStatus != null && !auditStatus.isEmpty()) {
            builder.queryParam("auditStatus", auditStatus);
        }
        if (keyword != null && !keyword.isBlank()) {
            builder.queryParam("keyword", keyword.trim());
        }
        if (page != null && page >= 0) {
            builder.queryParam("page", page);
        }
        return "redirect:" + builder.build().encode().toUriString();
    }

    @PostMapping("/textbooks/{id}/audit")
    public String auditTextbook(@PathVariable Long id,
                                @RequestParam String status,
                                @RequestParam(required = false) String remark,
                                @RequestParam(required = false) String statusFilter,
                                @RequestParam(required = false) Integer page,
                                HttpServletRequest request,
                                RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        try {
            Textbook.TextbookStatus textbookStatus = Textbook.TextbookStatus.valueOf(status);
            textbookService.audit(id, textbookStatus, remark);
            redirectAttributes.addFlashAttribute("selectionReset", true);
            auditLogService.log(admin, "AUDIT_TEXTBOOK", "教材审核", "审核教材ID:" + id + " 结果:" + status, request);
            redirectAttributes.addFlashAttribute("success", "教材审核已更新");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "无效的审核状态");
        }
        return "redirect:/admin/textbooks" + buildTextbookAdminQuery(statusFilter, page);
    }

    @PostMapping("/textbooks/batch")
    public String batchAuditTextbooks(@RequestParam String action,
                                      @RequestParam(defaultValue = "false") boolean selectAll,
                                      @RequestParam(required = false) List<Long> includedIds,
                                      @RequestParam(required = false) List<Long> excludedIds,
                                      @RequestParam(required = false) String statusFilter,
                                      @RequestParam(required = false) Integer page,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        Textbook.TextbookStatus filter = parseTextbookStatus(statusFilter);
        List<Long> targetTextbookIds = textbookService.resolveSelectedTextbookIds(filter, selectAll, includedIds, excludedIds);
        if (targetTextbookIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "请至少选择一本教材");
            return "redirect:/admin/textbooks" + buildTextbookAdminQuery(statusFilter, page);
        }

        Textbook.TextbookStatus targetStatus;
        String remark;
        if ("approve".equalsIgnoreCase(action)) {
            targetStatus = Textbook.TextbookStatus.APPROVED;
            remark = "批量审核通过";
        } else if ("reject".equalsIgnoreCase(action)) {
            targetStatus = Textbook.TextbookStatus.REJECTED;
            remark = "批量审核拒绝";
        } else {
            redirectAttributes.addFlashAttribute("error", "无效批量操作");
            return "redirect:/admin/textbooks" + buildTextbookAdminQuery(statusFilter, page);
        }

        int success = 0;
        List<String> skippedReasons = new ArrayList<>();
        for (Long textbookId : targetTextbookIds) {
            try {
                textbookService.audit(textbookId, targetStatus, remark);
                success++;
            } catch (Exception e) {
                skippedReasons.add(e.getMessage());
            }
        }

        auditLogService.log(admin, "BATCH_AUDIT_TEXTBOOK", "教材审核", "批量操作:" + action + " 数量:" + success, request);
        if (success == 0) {
            redirectAttributes.addFlashAttribute("error", "批量审核未成功执行，请检查所选教材是否可用");
        } else if (skippedReasons.isEmpty()) {
            redirectAttributes.addFlashAttribute("success", "批量审核完成，成功处理 " + success + " 条记录");
        } else {
            redirectAttributes.addFlashAttribute("success", "批量审核完成，成功处理 " + success + " 条记录，部分教材已自动跳过");
        }
        redirectAttributes.addFlashAttribute("selectionReset", true);
        return "redirect:/admin/textbooks" + buildTextbookAdminQuery(statusFilter, page);
    }

    private String buildTextbookAdminQuery(String status, Integer page) {
        StringBuilder builder = new StringBuilder();
        if (status != null && !status.isEmpty()) {
            builder.append("status=").append(status);
        }
        if (page != null && page >= 0) {
            if (builder.length() > 0) {
                builder.append('&');
            }
            builder.append("page=").append(page);
        }
        return builder.length() > 0 ? "?" + builder : "";
    }

    private String buildOrderRedirect(String status, Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/admin/orders");
        if (status != null && !status.isEmpty()) {
            builder.queryParam("status", status);
        }
        if (page != null && page >= 0) {
            builder.queryParam("page", page);
        }
        return "redirect:" + builder.build().encode().toUriString();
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
    public String createAnnouncement(@RequestParam String title,
                                     @RequestParam String content,
                                     @RequestParam(required = false) Boolean top,
                                     HttpServletRequest request,
                                     RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        announcementService.create(admin, title, content, top);
        auditLogService.log(admin, "CREATE_ANNOUNCEMENT", "公告管理", "创建公告:" + title, request);
        redirectAttributes.addFlashAttribute("success", "公告已创建");
        return "redirect:/admin/announcements";
    }

    @PostMapping("/announcements/{id}/publish")
    public String publishAnnouncement(@PathVariable Long id,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        announcementService.publish(id);
        auditLogService.log(admin, "PUBLISH_ANNOUNCEMENT", "公告管理", "发布公告ID:" + id, request);
        redirectAttributes.addFlashAttribute("success", "公告已发布");
        return "redirect:/admin/announcements";
    }

    @GetMapping("/announcements/{id}/edit")
    public String editAnnouncementForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        getCurrentUser();
        Announcement announcement = announcementService.getById(id);
        if (announcement == null) {
            redirectAttributes.addFlashAttribute("error", "公告不存在");
            return "redirect:/admin/announcements";
        }
        model.addAttribute("announcement", announcement);
        return "admin/announcement-edit";
    }

    @PostMapping("/announcements/{id}/edit")
    public String updateAnnouncement(@PathVariable Long id,
                                     @RequestParam String title,
                                     @RequestParam String content,
                                     @RequestParam(required = false) Boolean top,
                                     HttpServletRequest request,
                                     RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        announcementService.update(id, title, content, top);
        auditLogService.log(admin, "UPDATE_ANNOUNCEMENT", "公告管理", "编辑公告ID:" + id, request);
        redirectAttributes.addFlashAttribute("success", "公告已更新");
        return "redirect:/admin/announcements";
    }

    @PostMapping("/announcements/{id}/delete")
    public String deleteAnnouncement(@PathVariable Long id,
                                     HttpServletRequest request,
                                     RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser();
        announcementService.delete(id);
        auditLogService.log(admin, "DELETE_ANNOUNCEMENT", "公告管理", "删除公告ID:" + id, request);
        redirectAttributes.addFlashAttribute("success", "公告已删除");
        return "redirect:/admin/announcements";
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        getCurrentUser();
        List<Order> recentOrders = orderRepository.findByCreateTimeBetween(
                LocalDateTime.now().minusDays(30), LocalDateTime.now());
        double totalAmount = recentOrders.stream()
                .filter(order -> order.getStatus() == Order.OrderStatus.COMPLETED)
                .mapToDouble(order -> order.getTotalAmount().doubleValue())
                .sum();
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("textbookCount", textbookRepository.count());
        model.addAttribute("orderCount", orderRepository.count());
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
