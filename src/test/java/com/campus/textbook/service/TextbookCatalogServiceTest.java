package com.campus.textbook.service;

import com.campus.textbook.entity.Textbook;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextbookCatalogServiceTest {

    private final TextbookCatalogService textbookCatalogService = new TextbookCatalogService();

    @Test
    void applyCatalogDefaults_shouldNormalizeGenericBookAndAssignCover() {
        Textbook textbook = new Textbook();
        textbook.setId(17L);
        textbook.setName("标准教材-017");
        textbook.setAuthor("作者017");
        textbook.setCategory("计算机");
        textbook.setCondition("九成新");

        boolean changed = textbookCatalogService.applyCatalogDefaults(textbook);

        assertThat(changed).isTrue();
        assertThat(textbook.getName()).contains("（第");
        assertThat(textbook.getAuthor()).isNotBlank();
        assertThat(textbook.getPublisher()).isNotBlank();
        assertThat(textbook.getDescription()).contains("计算机");
        assertThat(textbook.getCoverImage()).isEqualTo("/images/textbooks/17.svg");
    }

    @Test
    void buildCoverSvg_shouldEmbedNormalizedTitleAndCategory() {
        Textbook textbook = new Textbook();
        textbook.setId(3L);
        textbook.setName("数据库系统概论（第4版）");
        textbook.setAuthor("王珊");
        textbook.setCategory("计算机");

        String svg = textbookCatalogService.buildCoverSvg(textbook);

        assertThat(svg).contains("数据库系统概论");
        assertThat(svg).contains("计算机");
        assertThat(svg).contains("CAMPUS TEXTBOOK");
    }
}
