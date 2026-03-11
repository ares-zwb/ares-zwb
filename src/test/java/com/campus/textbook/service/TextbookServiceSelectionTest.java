package com.campus.textbook.service;

import com.campus.textbook.entity.Textbook;
import com.campus.textbook.repository.TextbookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TextbookServiceSelectionTest {

    @Mock
    private TextbookRepository textbookRepository;

    @Spy
    private TextbookCatalogService textbookCatalogService = new TextbookCatalogService();

    @InjectMocks
    private TextbookService textbookService;

    @Test
    void resolveSelectedTextbookIds_shouldReturnIncludedIdsWhenSelectAllDisabled() {
        List<Long> result = textbookService.resolveSelectedTextbookIds(
                Textbook.TextbookStatus.PENDING,
                false,
                Arrays.asList(4L, 4L, 9L, null),
                List.of(2L)
        );

        assertThat(result).containsExactly(4L, 9L);
    }

    @Test
    void resolveSelectedTextbookIds_shouldLoadFilteredIdsWhenSelectAllEnabled() {
        Textbook first = new Textbook();
        first.setId(3L);
        Textbook second = new Textbook();
        second.setId(8L);
        when(textbookRepository.findAll(any(Specification.class), eq(Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(List.of(first, second));

        List<Long> result = textbookService.resolveSelectedTextbookIds(
                Textbook.TextbookStatus.PENDING,
                true,
                null,
                List.of(10L)
        );

        assertThat(result).containsExactly(3L, 8L);
    }
}
