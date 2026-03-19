package com.campus.textbook.controller;

import com.campus.textbook.entity.Store;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.repository.UserRepository;
import com.campus.textbook.service.StoreService;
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
@RequestMapping("/store")
public class StoreController {

    private final StoreService storeService;
    private final TextbookService textbookService;
    private final UserRepository userRepository;

    public StoreController(StoreService storeService, TextbookService textbookService, UserRepository userRepository) {
        this.storeService = storeService;
        this.textbookService = textbookService;
        this.userRepository = userRepository;
    }

    private int normalizePage(int page) {
        return Math.max(page, 0);
    }

    @GetMapping("/{merchantId}")
    public String detail(@PathVariable Long merchantId,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        Store store = storeService.getByMerchantId(merchantId);
        if (store == null) {
            return "redirect:/textbook/list";
        }

        Page<Textbook> textbooks = textbookService.findBySeller(
                store.getMerchant(),
                Textbook.TextbookStatus.APPROVED,
                PageRequest.of(normalizePage(page), 10)
        );

        model.addAttribute("store", store);
        model.addAttribute("textbooks", textbooks);
        model.addAttribute("currentUser", SecurityUtils.getCurrentUser(userRepository));
        return "store/detail";
    }
}
