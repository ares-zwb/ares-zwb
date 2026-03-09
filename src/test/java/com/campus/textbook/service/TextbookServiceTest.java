package com.campus.textbook.service;

import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.TextbookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TextbookServiceTest {

    @Mock
    private TextbookRepository textbookRepository;

    @Spy
    private TextbookCatalogService textbookCatalogService = new TextbookCatalogService();

    @InjectMocks
    private TextbookService textbookService;

    @Test
    void publish_shouldDefaultToPendingStatus() {
        User seller = new User();
        seller.setId(1L);

        when(textbookRepository.save(any(Textbook.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Textbook saved = textbookService.publish(
                seller, "数据结构", "严蔚敏", "清华大学出版社", "9787302147510",
                "专业课", "九成新", new BigDecimal("35.00"), 1, "测试", null, null
        );

        assertThat(saved.getStatus()).isEqualTo(Textbook.TextbookStatus.PENDING);
    }

    @Test
    void changeStatusBySeller_shouldRejectPendingTextbook() {
        User seller = new User();
        seller.setId(1L);

        Textbook textbook = new Textbook();
        textbook.setId(10L);
        textbook.setSeller(seller);
        textbook.setQuantity(5);
        textbook.setStatus(Textbook.TextbookStatus.PENDING);

        when(textbookRepository.findById(10L)).thenReturn(Optional.of(textbook));

        assertThatThrownBy(() -> textbookService.changeStatusBySeller(10L, seller, Textbook.TextbookStatus.APPROVED))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("未审核通过");
    }
}
