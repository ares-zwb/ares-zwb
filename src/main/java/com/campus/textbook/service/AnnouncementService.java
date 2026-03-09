package com.campus.textbook.service;

import com.campus.textbook.entity.Announcement;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.AnnouncementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    public Announcement getById(Long id) {
        return announcementRepository.findById(id).orElse(null);
    }

    public Page<Announcement> listPublished(Pageable pageable) {
        return announcementRepository.findByStatus(Announcement.AnnouncementStatus.PUBLISHED, pageable);
    }

    public List<Announcement> listRecentPublished(int limit) {
        int size = Math.max(1, Math.min(limit, 20));
        return announcementRepository.findByStatusOrderByTopDescCreateTimeDesc(
                Announcement.AnnouncementStatus.PUBLISHED, PageRequest.of(0, size));
    }

    @Transactional
    public Announcement create(User creator, String title, String content, Boolean top) {
        Announcement a = new Announcement();
        a.setTitle(title);
        a.setContent(content);
        a.setTop(Boolean.TRUE.equals(top));
        a.setCreator(creator);
        a.setStatus(Announcement.AnnouncementStatus.DRAFT);
        return announcementRepository.save(a);
    }

    @Transactional
    public Announcement publish(Long id) {
        Announcement a = announcementRepository.findById(id).orElseThrow(() -> new RuntimeException("公告不存在"));
        a.setStatus(Announcement.AnnouncementStatus.PUBLISHED);
        a.setPublishTime(java.time.LocalDateTime.now());
        a.setUpdateTime(java.time.LocalDateTime.now());
        return announcementRepository.save(a);
    }

    public Page<Announcement> listAll(Pageable pageable) {
        return announcementRepository.findAll(pageable);
    }

    @Transactional
    public Announcement update(Long id, String title, String content, Boolean top) {
        Announcement a = announcementRepository.findById(id).orElseThrow(() -> new RuntimeException("公告不存在"));
        a.setTitle(title);
        a.setContent(content);
        if (top != null) a.setTop(top);
        a.setUpdateTime(java.time.LocalDateTime.now());
        return announcementRepository.save(a);
    }

    @Transactional
    public void delete(Long id) {
        announcementRepository.deleteById(id);
    }
}
