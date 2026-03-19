package com.campus.textbook.controller;

import com.campus.textbook.entity.*;
import com.campus.textbook.repository.UserRepository;
import com.campus.textbook.service.*;
import com.campus.textbook.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import com.campus.textbook.entity.Message;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/merchant")
public class MerchantController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final StoreService storeService;
    private final TextbookService textbookService;
    private final OrderService orderService;
    private final MessageService messageService;
    private final AnnouncementService announcementService;
    private final com.campus.textbook.repository.TextbookRepository textbookRepository;
    private final com.campus.textbook.repository.OrderRepository orderRepository;

    public MerchantController(UserRepository userRepository, UserService userService,
                              StoreService storeService, TextbookService textbookService,
                              OrderService orderService, MessageService messageService,
                              AnnouncementService announcementService,
                              com.campus.textbook.repository.TextbookRepository textbookRepository,
                              com.campus.textbook.repository.OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.storeService = storeService;
        this.textbookService = textbookService;
        this.orderService = orderService;
        this.messageService = messageService;
        this.announcementService = announcementService;
        this.textbookRepository = textbookRepository;
        this.orderRepository = orderRepository;
    }

    private int normalizePage(int page) {
        return Math.max(page, 0);
    }

    private User getCurrentUser() {
        User u = SecurityUtils.getCurrentUser(userRepository);
        if (u == null) throw new RuntimeException("请先登录");
        if (u.getRole() != User.UserRole.MERCHANT) throw new RuntimeException("无权限");
        return u;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = getCurrentUser();
        Store store = storeService.getByMerchant(user);
        long onSaleCount = textbookRepository.countBySellerAndStatus(user, Textbook.TextbookStatus.APPROVED);
        long orderCount = orderRepository.countBySeller(user);
        BigDecimal revenue = orderService.getSellerRevenue(user);
        model.addAttribute("user", user);
        model.addAttribute("store", store);
        model.addAttribute("onSaleCount", onSaleCount);
        model.addAttribute("orderCount", orderCount);
        model.addAttribute("revenue", revenue != null ? revenue : BigDecimal.ZERO);
        model.addAttribute("announcements", announcementService.listRecentPublished(5));
        return "merchant/dashboard";
    }

    @GetMapping("/store")
    public String store(Model model) {
        User user = getCurrentUser();
        model.addAttribute("store", storeService.getByMerchant(user));
        model.addAttribute("user", user);
        return "merchant/store";
    }

    @PostMapping("/store")
    public String saveStore(@RequestParam String storeName, @RequestParam(required = false) String description,
                            @RequestParam(required = false) String address, @RequestParam(required = false) String contactPhone,
                            RedirectAttributes ra) {
        User user = getCurrentUser();
        storeService.createOrUpdate(user, storeName, description, address, contactPhone, null);
        ra.addFlashAttribute("success", "店铺信息已保存");
        return "redirect:/merchant/store";
    }

    @GetMapping("/textbook/list")
    public String textbooks(@RequestParam(required = false) String status,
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
        return "merchant/textbooks";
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
        return "redirect:/merchant/textbook/list" + buildTextbookQuery(status, keyword, page);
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
            return "redirect:/merchant/textbook/list" + buildTextbookQuery(status, keyword, page);
        }
        try {
            textbookService.changeStatusBySeller(id, user, target);
            ra.addFlashAttribute("success", target == Textbook.TextbookStatus.APPROVED ? "教材已上架" : "教材已下架");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/merchant/textbook/list" + buildTextbookQuery(status, keyword, page);
    }

    @GetMapping("/textbook/batch")
    public String batchPublishForm(Model model) {
        model.addAttribute("user", getCurrentUser());
        return "merchant/textbook-batch";
    }

    @PostMapping("/textbook/batch")
    public String batchPublish(@RequestParam("names") List<String> names,
                               @RequestParam("authors") List<String> authors,
                               @RequestParam("prices") List<BigDecimal> prices,
                               @RequestParam(value = "quantities", required = false) List<Integer> quantities,
                               @RequestParam(value = "isbns", required = false) List<String> isbns,
                               RedirectAttributes ra) {
        User user = getCurrentUser();
        Store store = storeService.getByMerchant(user);
        if (names == null || names.isEmpty()) {
            ra.addFlashAttribute("error", "请至少添加一本教材");
            return "redirect:/merchant/textbook/batch";
        }
        List<TextbookService.TextbookDto> items = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            String name = i < names.size() ? names.get(i) : "";
            String author = authors != null && i < authors.size() ? authors.get(i) : "";
            BigDecimal price = prices != null && i < prices.size() ? prices.get(i) : BigDecimal.ZERO;
            Integer qty = quantities != null && i < quantities.size() ? quantities.get(i) : 1;
            String isbn = isbns != null && i < isbns.size() ? isbns.get(i) : "";
            String normalizedName = name == null ? "" : name.trim();
            if (!normalizedName.isEmpty() && price != null && price.compareTo(BigDecimal.ZERO) > 0 && qty != null && qty > 0) {
                items.add(new TextbookService.TextbookDto(normalizedName, author, null, isbn, null, null, price, qty, null, null));
            }
        }
        if (items.isEmpty()) {
            ra.addFlashAttribute("error", "请至少填写一条完整且合法的教材数据（名称、价格>0、库存>0）");
            return "redirect:/merchant/textbook/batch";
        }
        textbookService.batchPublish(user, store, items);
        ra.addFlashAttribute("success", "已提交 " + items.size() + " 本教材，等待审核");
        return "redirect:/merchant/textbook/list";
    }

    @GetMapping("/orders")
    public String orders(@RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page, Model model) {
        User user = getCurrentUser();
        Order.OrderStatus st = null;
        try {
            if (status != null && !status.isEmpty()) st = Order.OrderStatus.valueOf(status);
        } catch (IllegalArgumentException ignored) {}
        Page<Order> list = orderService.findBySeller(user, st, PageRequest.of(normalizePage(page), 10));
        model.addAttribute("orders", list);
        model.addAttribute("statusFilter", status);
        return "merchant/orders";
    }

    @PostMapping("/order/{id}/ship")
    public String shipOrder(@PathVariable Long id, @RequestParam(required = false) String status, @RequestParam(required = false) Integer page, RedirectAttributes ra) {
        User user = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null || !order.getSeller().getId().equals(user.getId())) {
            ra.addFlashAttribute("error", "无权限操作该订单");
            return "redirect:/merchant/orders";
        }
        try {
            orderService.ship(id);
            ra.addFlashAttribute("success", "已标记发货");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/merchant/orders" + buildOrderQuery(status, page);
    }

    private String buildOrderQuery(String status, Integer page) {
        StringBuilder sb = new StringBuilder();
        if (status != null && !status.isEmpty()) sb.append("status=").append(status);
        if (page != null && page > 0) {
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

    @PostMapping("/order/{id}/complete")
    public String completeOrder(@PathVariable Long id, @RequestParam(required = false) String status, @RequestParam(required = false) Integer page, RedirectAttributes ra) {
        User user = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null || !order.getSeller().getId().equals(user.getId())) {
            ra.addFlashAttribute("error", "无权限操作该订单");
            return "redirect:/merchant/orders";
        }
        try {
            orderService.complete(id);
            ra.addFlashAttribute("success", "订单已完成");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/merchant/orders" + buildOrderQuery(status, page);
    }

    @GetMapping("/finance")
    public String finance(@RequestParam(required = false) Integer days, Model model) {
        User user = getCurrentUser();
        int dayRange = (days != null && days > 0) ? Math.min(days, 365) : 30;
        var end = java.time.LocalDateTime.now();
        var start = end.minusDays(dayRange);
        BigDecimal totalRevenue = orderService.getSellerRevenue(user);
        BigDecimal periodRevenue = orderRepository.sumAmountBySellerAndStatusAndCompleteTimeBetween(
                user, Order.OrderStatus.COMPLETED, start, end);
        var orderList = orderRepository.findBySellerAndStatusAndCompleteTimeBetween(
                user, Order.OrderStatus.COMPLETED, start, end);
        model.addAttribute("revenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        model.addAttribute("periodRevenue", periodRevenue != null ? periodRevenue : BigDecimal.ZERO);
        model.addAttribute("user", user);
        model.addAttribute("dayRange", dayRange);
        model.addAttribute("completedOrders", orderList);
        return "merchant/finance";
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
        return "merchant/messages";
    }

    @GetMapping("/announcements")
    public String announcements(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("announcements", announcementService.listPublished(PageRequest.of(normalizePage(page), 10)));
        return "merchant/announcements";
    }

    @PostMapping("/message/send")
    public String sendMessage(@RequestParam Long receiverId, @RequestParam String content,
                              @RequestParam(required = false) Long textbookId, RedirectAttributes ra) {
        User sender = getCurrentUser();
        String normalizedContent = content == null ? "" : content.trim();
        User receiver = userService.getById(receiverId);
        if (receiver == null) {
            ra.addFlashAttribute("error", "接收者不存在");
            return "redirect:/merchant/messages";
        }
        if (receiver.getId().equals(sender.getId())) {
            ra.addFlashAttribute("error", "不能给自己发消息");
            return "redirect:/merchant/messages";
        }
        if (normalizedContent.isEmpty()) {
            ra.addFlashAttribute("error", "消息内容不能为空");
            return "redirect:/merchant/messages?withUser=" + receiverId;
        }
        Textbook textbook = textbookId != null ? textbookService.getById(textbookId) : null;
        messageService.send(sender, receiver, normalizedContent, textbook);
        return "redirect:/merchant/messages?withUser=" + receiverId;
    }
}
