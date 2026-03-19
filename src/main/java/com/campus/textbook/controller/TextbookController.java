package com.campus.textbook.controller;

import com.campus.textbook.entity.Textbook;
import com.campus.textbook.repository.UserRepository;
import com.campus.textbook.service.TextbookService;
import com.campus.textbook.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/textbook")
public class TextbookController {

    private final TextbookService textbookService;
    private final UserRepository userRepository;

    public TextbookController(TextbookService textbookService, UserRepository userRepository) {
        this.textbookService = textbookService;
        this.userRepository = userRepository;
    }

    private int normalizePage(int page) {
        return Math.max(page, 0);
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Textbook> result = textbookService.listApproved(keyword, category,
                PageRequest.of(normalizePage(page), 15));
        model.addAttribute("textbooks", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        return "textbook/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Textbook t = textbookService.getById(id);
        if (t == null || t.getStatus() != Textbook.TextbookStatus.APPROVED
                || t.getQuantity() == null || t.getQuantity() <= 0) {
            return "redirect:/textbook/list";
        }
        model.addAttribute("textbook", t);
        model.addAttribute("currentUser", SecurityUtils.getCurrentUser(userRepository));
        return "textbook/detail";
    }
}
