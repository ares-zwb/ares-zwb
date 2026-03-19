package com.campus.textbook.service;

import com.campus.textbook.entity.Store;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.TextbookRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class TextbookService {

    private final TextbookRepository textbookRepository;
    private final TextbookCatalogService textbookCatalogService;

    public TextbookService(TextbookRepository textbookRepository, TextbookCatalogService textbookCatalogService) {
        this.textbookRepository = textbookRepository;
        this.textbookCatalogService = textbookCatalogService;
    }

    @Transactional
    public Textbook getById(Long id) {
        Textbook textbook = textbookRepository.findById(id).orElse(null);
        return normalizeAvailability(textbook);
    }

    @Transactional
    public Page<Textbook> listApproved(String keyword, String category, Pageable pageable) {
        synchronizeApprovedTextbooksWithNoInventory();
        Specification<Textbook> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), Textbook.TextbookStatus.APPROVED));
            predicates.add(cb.greaterThan(root.get("quantity"), 0));
            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("author")), pattern),
                        cb.like(cb.lower(root.get("isbn")), pattern),
                        cb.like(cb.lower(root.get("category")), pattern)
                ));
            }
            if (category != null && !category.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("category"), category.trim()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return textbookRepository.findAll(spec, pageable);
    }

    @Transactional
    public Textbook publish(User seller, String name, String author, String publisher, String isbn, String category,
                            String condition, BigDecimal price, Integer quantity, String description, String coverImage, Store store) {
        Textbook t = new Textbook();
        t.setName(name);
        t.setAuthor(author);
        t.setPublisher(publisher);
        t.setIsbn(isbn);
        t.setCategory(category);
        t.setCondition(condition);
        t.setPrice(price);
        t.setQuantity(quantity != null ? quantity : 1);
        t.setDescription(description);
        t.setCoverImage(coverImage);
        t.setSeller(seller);
        t.setStore(store);
        t.setStatus(Textbook.TextbookStatus.PENDING);
        Textbook saved = textbookRepository.save(t);
        if (textbookCatalogService.applyCatalogDefaults(saved)) {
            return textbookRepository.save(saved);
        }
        return saved;
    }

    @Transactional
    public List<Textbook> batchPublish(User seller, Store store, List<TextbookDto> items) {
        List<Textbook> result = new ArrayList<>();
        for (TextbookDto dto : items) {
            Textbook t = publish(seller, dto.name, dto.author, dto.publisher, dto.isbn, dto.category,
                    dto.condition, dto.price, dto.quantity, dto.description, dto.coverImage, store);
            result.add(t);
        }
        return result;
    }

    public Page<Textbook> findBySeller(User seller, Textbook.TextbookStatus status, Pageable pageable) {
        if (status != null) {
            return textbookRepository.findBySellerAndStatus(seller, status, pageable);
        }
        return textbookRepository.findBySeller(seller, pageable);
    }

    public Page<Textbook> findBySellerWithFilters(User seller, Textbook.TextbookStatus status, String keyword, Pageable pageable) {
        Specification<Textbook> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("seller"), seller));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("author")), pattern),
                        cb.like(cb.lower(root.get("isbn")), pattern),
                        cb.like(cb.lower(root.get("category")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return textbookRepository.findAll(spec, pageable);
    }

    @Transactional
    public Textbook audit(Long id, Textbook.TextbookStatus status, String remark) {
        Textbook t = textbookRepository.findById(id).orElseThrow(() -> new RuntimeException("教材不存在"));
        if (status == Textbook.TextbookStatus.APPROVED && (t.getQuantity() == null || t.getQuantity() <= 0)) {
            t.setStatus(Textbook.TextbookStatus.SOLD_OUT);
        } else {
            t.setStatus(status);
        }
        t.setAuditRemark(remark);
        t.setUpdateTime(LocalDateTime.now());
        return textbookRepository.save(t);
    }

    public Page<Textbook> findByStatus(Textbook.TextbookStatus status, Pageable pageable) {
        return status == null ? textbookRepository.findAll(pageable) : textbookRepository.findByStatus(status, pageable);
    }

    public List<Long> resolveSelectedTextbookIds(Textbook.TextbookStatus status, boolean selectAll,
                                                 List<Long> includedIds, List<Long> excludedIds) {
        Set<Long> normalizedIncludedIds = normalizeIds(includedIds);
        Set<Long> normalizedExcludedIds = normalizeIds(excludedIds);
        if (selectAll) {
            return textbookRepository.findAll(
                            buildTextbookStatusSpecification(status, normalizedExcludedIds),
                            Sort.by(Sort.Direction.ASC, "id"))
                    .stream()
                    .map(Textbook::getId)
                    .toList();
        }
        return new ArrayList<>(normalizedIncludedIds);
    }

    @Transactional
    public Textbook updateBySeller(Long id, User seller, BigDecimal price, Integer quantity, String description) {
        Textbook t = textbookRepository.findById(id).orElseThrow(() -> new RuntimeException("教材不存在"));
        if (!t.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("无权限操作该教材");
        }
        if (price != null) {
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("价格必须大于 0");
            }
            t.setPrice(price);
        }
        if (quantity != null) {
            if (quantity < 0) {
                throw new RuntimeException("库存不能小于 0");
            }
            t.setQuantity(quantity);
            if (quantity == 0 && t.getStatus() == Textbook.TextbookStatus.APPROVED) {
                t.setStatus(Textbook.TextbookStatus.SOLD_OUT);
            }
        }
        if (description != null) {
            t.setDescription(description);
        }
        t.setUpdateTime(LocalDateTime.now());
        return textbookRepository.save(t);
    }

    @Transactional
    public Textbook changeStatusBySeller(Long id, User seller, Textbook.TextbookStatus status) {
        Textbook t = textbookRepository.findById(id).orElseThrow(() -> new RuntimeException("教材不存在"));
        if (!t.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("无权限操作该教材");
        }
        if (t.getStatus() == Textbook.TextbookStatus.PENDING || t.getStatus() == Textbook.TextbookStatus.REJECTED) {
            throw new RuntimeException("当前教材未审核通过，无法执行上架或下架操作");
        }
        if (status != Textbook.TextbookStatus.APPROVED && status != Textbook.TextbookStatus.SOLD_OUT) {
            throw new RuntimeException("仅支持上架或下架操作");
        }
        if (status == Textbook.TextbookStatus.APPROVED && (t.getQuantity() == null || t.getQuantity() <= 0)) {
            throw new RuntimeException("库存为 0，无法上架");
        }
        t.setStatus(status);
        t.setUpdateTime(LocalDateTime.now());
        return textbookRepository.save(t);
    }

    public record TextbookDto(String name, String author, String publisher, String isbn, String category,
                              String condition, BigDecimal price, Integer quantity, String description, String coverImage) {
    }

    private Specification<Textbook> buildTextbookStatusSpecification(Textbook.TextbookStatus status, Set<Long> excludedIds) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (excludedIds != null && !excludedIds.isEmpty()) {
                predicates.add(cb.not(root.get("id").in(excludedIds)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Set<Long> normalizeIds(List<Long> ids) {
        Set<Long> normalized = new LinkedHashSet<>();
        if (ids == null) {
            return normalized;
        }
        for (Long id : ids) {
            if (id != null && id > 0) {
                normalized.add(id);
            }
        }
        return normalized;
    }

    private void synchronizeApprovedTextbooksWithNoInventory() {
        List<Textbook> invalidApprovedTextbooks =
                textbookRepository.findByStatusAndQuantityLessThanEqual(Textbook.TextbookStatus.APPROVED, 0);
        if (invalidApprovedTextbooks.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        invalidApprovedTextbooks.forEach(textbook -> {
            textbook.setStatus(Textbook.TextbookStatus.SOLD_OUT);
            textbook.setUpdateTime(now);
        });
        textbookRepository.saveAll(invalidApprovedTextbooks);
    }

    private Textbook normalizeAvailability(Textbook textbook) {
        if (textbook == null) {
            return null;
        }
        if (textbook.getStatus() == Textbook.TextbookStatus.APPROVED
                && (textbook.getQuantity() == null || textbook.getQuantity() <= 0)) {
            textbook.setStatus(Textbook.TextbookStatus.SOLD_OUT);
            textbook.setUpdateTime(LocalDateTime.now());
            return textbookRepository.save(textbook);
        }
        return textbook;
    }
}
