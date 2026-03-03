package com.campus.textbook.service;

import com.campus.textbook.entity.Store;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.TextbookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class TextbookService {

    private final TextbookRepository textbookRepository;

    public TextbookService(TextbookRepository textbookRepository) {
        this.textbookRepository = textbookRepository;
    }

    public Textbook getById(Long id) {
        return textbookRepository.findById(id).orElse(null);
    }

    public Page<Textbook> listApproved(String keyword, String category, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return textbookRepository.searchByKeyword(keyword.trim(), Textbook.TextbookStatus.APPROVED, pageable);
        }
        Specification<Textbook> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), Textbook.TextbookStatus.APPROVED));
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
        // 发布后直接视为已上架
        t.setStatus(Textbook.TextbookStatus.APPROVED);
        return textbookRepository.save(t);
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

    @Transactional
    public Textbook audit(Long id, Textbook.TextbookStatus status, String remark) {
        Textbook t = textbookRepository.findById(id).orElseThrow(() -> new RuntimeException("教材不存在"));
        t.setStatus(status);
        t.setAuditRemark(remark);
        t.setUpdateTime(java.time.LocalDateTime.now());
        return textbookRepository.save(t);
    }

    public Page<Textbook> findByStatus(Textbook.TextbookStatus status, Pageable pageable) {
        return textbookRepository.findByStatus(status, pageable);
    }

    public record TextbookDto(String name, String author, String publisher, String isbn, String category,
                              String condition, java.math.BigDecimal price, Integer quantity, String description, String coverImage) {}
}
