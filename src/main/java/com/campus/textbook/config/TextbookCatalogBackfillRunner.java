package com.campus.textbook.config;

import com.campus.textbook.entity.Textbook;
import com.campus.textbook.repository.TextbookRepository;
import com.campus.textbook.service.TextbookCatalogService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@ConditionalOnProperty(prefix = "app.catalog", name = "backfill-enabled", havingValue = "true", matchIfMissing = true)
public class TextbookCatalogBackfillRunner implements CommandLineRunner {

    private final TextbookRepository textbookRepository;
    private final TextbookCatalogService textbookCatalogService;

    public TextbookCatalogBackfillRunner(TextbookRepository textbookRepository,
                                         TextbookCatalogService textbookCatalogService) {
        this.textbookRepository = textbookRepository;
        this.textbookCatalogService = textbookCatalogService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        List<Textbook> textbooks = textbookRepository.findAll();
        boolean changed = false;
        for (Textbook textbook : textbooks) {
            changed |= textbookCatalogService.applyCatalogDefaults(textbook);
        }
        if (changed) {
            textbookRepository.saveAll(textbooks);
        }
    }
}
