package com.campus.textbook.controller;

import com.campus.textbook.entity.*;
import com.campus.textbook.repository.OrderRepository;
import com.campus.textbook.repository.TextbookRepository;
import com.campus.textbook.repository.UserRepository;
import com.campus.textbook.service.*;
import com.campus.textbook.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserRepository userRepository;
    private final TextbookRepository textbookRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final TextbookService textbookService;
    private final OrderService orderService;
    private final MessageService messageService;
    private final AnnouncementService announcementService;

    public StudentController(UserRepository userRepository, TextbookRepository textbookRepository,
                             OrderRepository orderRepository, UserService userService,
                             TextbookService textbookService, OrderService orderService,
                             MessageService messageService, AnnouncementService announcementService) {
        this.userRepository = userRepository;
        this.textbookRepository = textbookRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.textbookService = textbookService;
        this.orderService = orderService;
        this.messageService = messageService;
        this.announcementService = announcementService;
    }

    private int normalizePage(int page) {
        return Math.max(page, 0);
    }

    private User getCurrentUser() {
        User u = SecurityUtils.getCurrentUser(userRepository);
        if (u == null) throw new RuntimeException("请先登录");
        if (u.getRole() != User.UserRole.STUDENT) throw new RuntimeException("无权限");
        return u;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = getCurrentUser();
        long approvedTextbookCount = textbookRepository.countBySellerAndStatus(user, Textbook.TextbookStatus.APPROVED);
        long buyOrderCount = orderRepository.countByBuyer(user);
        long sellOrderCount = orderRepository.countBySeller(user);
        model.addAttribute("user", user);
        model.addAttribute("announcements", announcementService.listRecentPublished(5));
        model.addAttribute("unreadCount", messageService.countUnread(user));
        model.addAttribute("approvedTextbookCount", approvedTextbookCount);
        model.addAttribute("buyOrderCount", buyOrderCount);
        model.addAttribute("sellOrderCount", sellOrderCount);
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("user", getCurrentUser());
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam(required = false) String realName,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String email,
                                RedirectAttributes ra) {
        User user = getCurrentUser();
        userService.updateProfile(user.getId(), realName, phone, email, null);
        ra.addFlashAttribute("success", "个人信息已更新");
        return "redirect:/student/profile";
    }

    @GetMapping("/textbook/my")
    public String myTextbooks(@RequestParam(required = false) String status,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(defaultValue = "0") int page, Model model) {
        User user = getCurrentUser();
        Textbook.TextbookStatus st = null;
        try {
            if (status != null && !status.isEmpty()) st = Textbook.TextbookStatus.valueOf(status);
        } catch (IllegalArgumentException ignored) {}
        Page<Textbook> list = textbookService.findBySellerWithFilters(user, st, keyword, PageRequest.of(normalizePage(page), 10));
        model.addAttribute("textbooks", list);
        model.addAttribute("statusFilter", status);
        model.addAttribute("keyword", keyword);
        return "student/my-textbooks";
    }

    @PostMapping("/textbook/{id}/update")
    public String updateTextbook(@PathVariable Long id,
                                 @RequestParam(required = false) BigDecimal price,
                                 @RequestParam(required = false) Integer quantity,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) String status,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) Integer page,
                                 RedirectAttributes ra) {
        User user = getCurrentUser();
        try {
            textbookService.updateBySeller(id, user, price, quantity, description);
            ra.addFlashAttribute("success", "教材信息已更新");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/textbook/my" + buildTextbookQuery(status, keyword, page);
    }

    @PostMapping("/textbook/{id}/status")
    public String changeTextbookStatus(@PathVariable Long id,
                                       @RequestParam String action,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer page,
                                       RedirectAttributes ra) {
        User user = getCurrentUser();
        Textbook.TextbookStatus target;
        if ("up".equalsIgnoreCase(action)) {
            target = Textbook.TextbookStatus.APPROVED;
        } else if ("down".equalsIgnoreCase(action)) {
            target = Textbook.TextbookStatus.SOLD_OUT;
        } else {
            ra.addFlashAttribute("error", "无效操作");
            return "redirect:/student/textbook/my" + buildTextbookQuery(status, keyword, page);
        }
        try {
            textbookService.changeStatusBySeller(id, user, target);
            ra.addFlashAttribute("success", target == Textbook.TextbookStatus.APPROVED ? "教材已上架" : "教材已下架");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/textbook/my" + buildTextbookQuery(status, keyword, page);
    }

    @GetMapping("/textbook/publish")
    public String publishForm(Model model) {
        model.addAttribute("user", getCurrentUser());
        return "student/textbook-publish";
    }

    @PostMapping("/textbook/publish")
    public String publish(@RequestParam String name, @RequestParam(required = false) String author,
                          @RequestParam(required = false) String publisher, @RequestParam(required = false) String isbn,
                          @RequestParam(required = false) String category, @RequestParam(required = false) String condition,
                            @RequestParam java.math.BigDecimal price, @RequestParam(defaultValue = "1") Integer quantity,
                            @RequestParam(required = false) String description,
                            @RequestParam(required = false) String coverImage,
                            RedirectAttributes ra) {
        User user = getCurrentUser();
        textbookService.publish(user, name, author, publisher, isbn, category, condition, price, quantity, description, coverImage, null);
        ra.addFlashAttribute("success", "教材已提交，等待审核");
        return "redirect:/student/textbook/my";
    }

    @GetMapping("/orders")
    public String orders(@RequestParam(required = false) String status, @RequestParam(defaultValue = "buy") String type,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        User user = getCurrentUser();
        Order.OrderStatus st = null;
        try {
            if (status != null && !status.isEmpty()) st = Order.OrderStatus.valueOf(status);
        } catch (IllegalArgumentException ignored) {}
        String normalizedType = "sell".equals(type) ? "sell" : "buy";
        Page<Order> list = "sell".equals(normalizedType)
                ? orderService.findBySeller(user, st, PageRequest.of(normalizePage(page), 10))
                : orderService.findByBuyer(user, st, PageRequest.of(normalizePage(page), 10));
        model.addAttribute("orders", list);
        model.addAttribute("statusFilter", status);
        model.addAttribute("orderType", normalizedType);
        return "student/orders";
    }

    @PostMapping("/order/create")
    public String createOrder(@RequestParam Long textbookId, @RequestParam Integer quantity,
                              @RequestParam String address, @RequestParam String contactPhone,
                              @RequestParam(required = false) String remark, RedirectAttributes ra) {
        User buyer = getCurrentUser();
        if (quantity == null || quantity <= 0) {
            ra.addFlashAttribute("error", "购买数量必须大于 0");
            return "redirect:/textbook/detail/" + textbookId;
        }
        Textbook t = textbookService.getById(textbookId);
        if (t == null) {
            ra.addFlashAttribute("error", "教材不存在");
            return "redirect:/textbook/list";
        }
        User seller = t.getSeller();
        if (buyer.getId().equals(seller.getId())) {
            ra.addFlashAttribute("error", "不能购买自己发布的教材");
            return "redirect:/textbook/detail/" + textbookId;
        }
        List<OrderService.OrderItemDto> items = List.of(new OrderService.OrderItemDto(textbookId, quantity));
        try {
            orderService.create(buyer, seller, items, address, contactPhone, remark);
            ra.addFlashAttribute("success", "订单创建成功，请尽快付款");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/orders";
    }

    @PostMapping("/order/{id}/pay")
    public String payOrder(@PathVariable Long id, @RequestParam(required = false) String type, @RequestParam(required = false) String status, RedirectAttributes ra) {
        User user = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null || !order.getBuyer().getId().equals(user.getId())) {
            ra.addFlashAttribute("error", "无权限操作该订单");
            return "redirect:/student/orders";
        }
        try {
            orderService.pay(id);
            ra.addFlashAttribute("success", "付款成功");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/orders" + buildOrderQuery(type, status);
    }

    @PostMapping("/order/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, @RequestParam(required = false) String type, @RequestParam(required = false) String status, RedirectAttributes ra) {
        User user = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null || !order.getBuyer().getId().equals(user.getId())) {
            ra.addFlashAttribute("error", "无权限操作该订单");
            return "redirect:/student/orders";
        }
        try {
            orderService.cancel(id);
            ra.addFlashAttribute("success", "订单已取消");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/orders" + buildOrderQuery(type, status);
    }

    @PostMapping("/order/{id}/delete")
    public String deleteOrder(@PathVariable Long id,
                              @RequestParam(required = false) String type,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false) Integer page,
                              RedirectAttributes ra) {
        User user = getCurrentUser();
        Order order = orderService.getById(id);
        boolean isParticipant = order != null
                && ((order.getBuyer() != null && order.getBuyer().getId().equals(user.getId()))
                || (order.getSeller() != null && order.getSeller().getId().equals(user.getId())));
        if (!isParticipant) {
            ra.addFlashAttribute("error", "无权限操作该订单");
            return "redirect:/student/orders";
        }
        try {
            orderService.deleteByUser(id, user);
            ra.addFlashAttribute("success", "订单已删除");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/orders" + buildOrderQuery(type, status, page);
    }

    private String buildOrderQuery(String type, String status) {
        return buildOrderQuery(type, status, null);
    }

    private String buildOrderQuery(String type, String status, Integer page) {
        StringBuilder sb = new StringBuilder();
        if (type != null && !type.isEmpty()) sb.append("type=").append(type);
        if (status != null && !status.isEmpty()) {
            if (sb.length() > 0) sb.append("&");
            sb.append("status=").append(status);
        }
        if (page != null && page >= 0) {
            if (sb.length() > 0) sb.append("&");
            sb.append("page=").append(page);
        }
        return sb.length() > 0 ? "?" + sb : "";
    }

    private String buildTextbookQuery(String status, String keyword, Integer page) {
        StringBuilder sb = new StringBuilder();
        if (status != null && !status.isEmpty()) sb.append("status=").append(status);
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

    @GetMapping("/messages")
    public String messages(@RequestParam(required = false) Long withUser, @RequestParam(defaultValue = "0") int page, Model model) {
        User user = getCurrentUser();
        if (withUser != null) {
            User other = userService.getById(withUser);
            if (other != null && !other.getId().equals(user.getId())) {
                messageService.markConversationAsRead(user, other);
                model.addAttribute("conversation", messageService.getConversationList(user, other));
                model.addAttribute("otherUser", other);
            }
        }
        Page<Message> list = messageService.getMyMessages(user, PageRequest.of(normalizePage(page), 20));
        model.addAttribute("contacts", messageService.listRecentContacts(user));
        model.addAttribute("messages", list);
        model.addAttribute("withUser", withUser);
        model.addAttribute("unreadCount", messageService.countUnread(user));
        model.addAttribute("user", user);
        return "student/messages";
    }

    @PostMapping("/message/send")
    public String sendMessage(@RequestParam Long receiverId, @RequestParam String content,
                              @RequestParam(required = false) Long textbookId, RedirectAttributes ra) {
        User sender = getCurrentUser();
        String normalizedContent = content == null ? "" : content.trim();
        User receiver = userService.getById(receiverId);
        if (receiver == null) {
            ra.addFlashAttribute("error", "接收者不存在");
            return "redirect:/student/messages";
        }
        if (receiver.getId().equals(sender.getId())) {
            ra.addFlashAttribute("error", "不能给自己发消息");
            return "redirect:/student/messages";
        }
        if (normalizedContent.isEmpty()) {
            ra.addFlashAttribute("error", "消息内容不能为空");
            return "redirect:/student/messages?withUser=" + receiverId;
        }
        Textbook textbook = textbookId != null ? textbookService.getById(textbookId) : null;
        messageService.send(sender, receiver, normalizedContent, textbook);
        return "redirect:/student/messages?withUser=" + receiverId;
    }

    @GetMapping("/announcements")
    public String announcements(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("announcements", announcementService.listPublished(PageRequest.of(normalizePage(page), 10)));
        return "student/announcements";
    }
}
