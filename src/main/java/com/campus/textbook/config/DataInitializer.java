package com.campus.textbook.config;

import com.campus.textbook.entity.Announcement;
import com.campus.textbook.entity.Store;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.AnnouncementRepository;
import com.campus.textbook.repository.StoreRepository;
import com.campus.textbook.repository.TextbookRepository;
import com.campus.textbook.repository.UserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final TextbookRepository textbookRepository;
    private final AnnouncementRepository announcementRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           StoreRepository storeRepository,
                           TextbookRepository textbookRepository,
                           AnnouncementRepository announcementRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.storeRepository = storeRepository;
        this.textbookRepository = textbookRepository;
        this.announcementRepository = announcementRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        User admin = ensureAdmin();
        User merchant = ensureMerchant();
        User student = ensureStudent();
        Store store = ensureStore(merchant);

        if (textbookRepository.count() == 0) {
            seedTextbooks(student, merchant, store);
        }
        if (announcementRepository.count() == 0) {
            seedAnnouncements(admin);
        }
    }

    private User ensureAdmin() {
        return userRepository.findByUsername("admin").orElseGet(() -> {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRealName("系统管理员");
            admin.setRole(User.UserRole.ADMIN);
            admin.setAuditStatus(User.AuditStatus.APPROVED);
            admin.setEnabled(true);
            return userRepository.save(admin);
        });
    }

    private User ensureMerchant() {
        return userRepository.findByUsername("merchant_demo").orElseGet(() -> {
            User user = new User();
            user.setUsername("merchant_demo");
            user.setPassword(passwordEncoder.encode("demo123"));
            user.setRealName("教材商家示例");
            user.setPhone("13800001234");
            user.setEmail("merchant_demo@campus.local");
            user.setRole(User.UserRole.MERCHANT);
            user.setAuditStatus(User.AuditStatus.APPROVED);
            user.setEnabled(true);
            return userRepository.save(user);
        });
    }

    private User ensureStudent() {
        return userRepository.findByUsername("student_demo").orElseGet(() -> {
            User user = new User();
            user.setUsername("student_demo");
            user.setPassword(passwordEncoder.encode("demo123"));
            user.setRealName("学生示例");
            user.setPhone("13900005678");
            user.setEmail("student_demo@campus.local");
            user.setStudentNo("2023001001");
            user.setRole(User.UserRole.STUDENT);
            user.setAuditStatus(User.AuditStatus.APPROVED);
            user.setEnabled(true);
            return userRepository.save(user);
        });
    }

    private Store ensureStore(User merchant) {
        return storeRepository.findByMerchant(merchant).orElseGet(() -> {
            Store store = new Store();
            store.setMerchant(merchant);
            store.setStoreName("知行教材书屋");
            store.setDescription("专注工科与公共课二手教材，支持校内当日自提。");
            store.setAddress("教学区东门创业中心 1F-03");
            store.setContactPhone("13800001234");
            store.setCreateTime(LocalDateTime.now());
            return storeRepository.save(store);
        });
    }

    private void seedTextbooks(User studentSeller, User merchantSeller, Store store) {
        List<Textbook> seedData = new ArrayList<>();

        seedData.add(buildTextbook(studentSeller, null, "线性代数（同济第7版）", "同济大学数学系", "高等教育出版社",
                "9787040396638", "公共基础课", "九成新", new BigDecimal("28.00"), 2,
                "无明显笔记，封面有轻微折痕", Textbook.TextbookStatus.APPROVED));
        seedData.add(buildTextbook(studentSeller, null, "大学物理学（上册）", "张三慧", "清华大学出版社",
                "9787302513476", "公共基础课", "八五成新", new BigDecimal("32.00"), 1,
                "含配套习题册", Textbook.TextbookStatus.APPROVED));
        seedData.add(buildTextbook(studentSeller, null, "概率论与数理统计", "盛骤", "高等教育出版社",
                "9787040518368", "公共基础课", "九五成新", new BigDecimal("26.50"), 3,
                "少量铅笔标注", Textbook.TextbookStatus.APPROVED));

        seedData.add(buildTextbook(merchantSeller, store, "数据结构（C语言版）", "严蔚敏", "清华大学出版社",
                "9787302147510", "计算机专业课", "全新", new BigDecimal("49.00"), 12,
                "新到正版教材，支持批量购买", Textbook.TextbookStatus.APPROVED));
        seedData.add(buildTextbook(merchantSeller, store, "操作系统概念（第10版）", "Abraham Silberschatz", "机械工业出版社",
                "9787111604365", "计算机专业课", "九成新", new BigDecimal("56.00"), 5,
                "含章节导图打印资料", Textbook.TextbookStatus.APPROVED));
        seedData.add(buildTextbook(merchantSeller, store, "计算机网络：自顶向下方法", "James F. Kurose", "机械工业出版社",
                "9787111599715", "计算机专业课", "八成新", new BigDecimal("41.00"), 0,
                "库存售罄，待补货", Textbook.TextbookStatus.SOLD_OUT));

        seedData.add(buildTextbook(merchantSeller, store, "Java核心技术 卷I", "Cay S. Horstmann", "机械工业出版社",
                "9787111656807", "软件开发", "全新", new BigDecimal("68.00"), 6,
                "适合Java后端课程与实训", Textbook.TextbookStatus.PENDING));
        seedData.add(buildTextbook(studentSeller, null, "高等数学（下册）", "同济大学数学系", "高等教育出版社",
                "9787040396621", "公共基础课", "七成新", new BigDecimal("18.00"), 1,
                "笔记较多，适合复习", Textbook.TextbookStatus.PENDING));

        textbookRepository.saveAll(seedData);
    }

    private Textbook buildTextbook(User seller, Store store, String name, String author, String publisher,
                                   String isbn, String category, String condition, BigDecimal price,
                                   Integer quantity, String description, Textbook.TextbookStatus status) {
        Textbook textbook = new Textbook();
        textbook.setSeller(seller);
        textbook.setStore(store);
        textbook.setName(name);
        textbook.setAuthor(author);
        textbook.setPublisher(publisher);
        textbook.setIsbn(isbn);
        textbook.setCategory(category);
        textbook.setCondition(condition);
        textbook.setPrice(price);
        textbook.setQuantity(quantity);
        textbook.setDescription(description);
        textbook.setStatus(status);
        textbook.setCreateTime(LocalDateTime.now());
        textbook.setUpdateTime(LocalDateTime.now());
        return textbook;
    }

    private void seedAnnouncements(User admin) {
        Announcement a1 = new Announcement();
        a1.setTitle("平台试运行通知");
        a1.setContent("教材交易平台已进入试运行阶段，欢迎同学们发布闲置教材并反馈体验问题。");
        a1.setCreator(admin);
        a1.setTop(true);
        a1.setStatus(Announcement.AnnouncementStatus.PUBLISHED);
        a1.setPublishTime(LocalDateTime.now().minusDays(2));

        Announcement a2 = new Announcement();
        a2.setTitle("交易安全提醒");
        a2.setContent("建议优先选择校内公共区域当面交易，付款前请确认教材版本、ISBN 与成色信息。");
        a2.setCreator(admin);
        a2.setTop(false);
        a2.setStatus(Announcement.AnnouncementStatus.PUBLISHED);
        a2.setPublishTime(LocalDateTime.now().minusDays(1));

        announcementRepository.saveAll(List.of(a1, a2));
    }
}
