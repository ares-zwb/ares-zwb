package com.campus.textbook.controller;

import com.campus.textbook.entity.Textbook;
import com.campus.textbook.service.TextbookCatalogService;
import com.campus.textbook.service.TextbookService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@RestController
public class TextbookCoverController {

    private final TextbookService textbookService;
    private final TextbookCatalogService textbookCatalogService;

    public TextbookCoverController(TextbookService textbookService,
                                   TextbookCatalogService textbookCatalogService) {
        this.textbookService = textbookService;
        this.textbookCatalogService = textbookCatalogService;
    }

    @GetMapping(value = "/images/textbooks/{id}.svg", produces = "image/svg+xml")
    @ResponseBody
    public ResponseEntity<byte[]> cover(@PathVariable Long id) {
        Textbook textbook = textbookService.getById(id);
        if (textbook == null) {
            return ResponseEntity.notFound().build();
        }
        String svg = textbookCatalogService.buildCoverSvg(textbook);
        return ResponseEntity.ok()
                .contentType(new MediaType("image", "svg+xml", StandardCharsets.UTF_8))
                .cacheControl(CacheControl.maxAge(6, TimeUnit.HOURS).cachePublic())
                .body(svg.getBytes(StandardCharsets.UTF_8));
    }
}
