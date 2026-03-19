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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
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
                seller, "Data Structure", "Author", "Publisher", "9787302147510",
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
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void listApproved_shouldAutoMarkZeroInventoryTextbookAsSoldOut() {
        Textbook staleApproved = new Textbook();
        staleApproved.setId(8L);
        staleApproved.setQuantity(0);
        staleApproved.setStatus(Textbook.TextbookStatus.APPROVED);

        when(textbookRepository.findByStatusAndQuantityLessThanEqual(Textbook.TextbookStatus.APPROVED, 0))
                .thenReturn(List.of(staleApproved));
        when(textbookRepository.saveAll(any())).thenReturn(List.of(staleApproved));
        when(textbookRepository.findAll(any(Specification.class), eq(PageRequest.of(0, 15))))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 15), 0));

        textbookService.listApproved(null, null, PageRequest.of(0, 15));

        assertThat(staleApproved.getStatus()).isEqualTo(Textbook.TextbookStatus.SOLD_OUT);
        verify(textbookRepository).saveAll(List.of(staleApproved));
    }

    @Test
    void getById_shouldNormalizeApprovedTextbookWithNoInventory() {
        Textbook textbook = new Textbook();
        textbook.setId(12L);
        textbook.setQuantity(0);
        textbook.setStatus(Textbook.TextbookStatus.APPROVED);

        when(textbookRepository.findById(12L)).thenReturn(Optional.of(textbook));
        when(textbookRepository.save(any(Textbook.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Textbook result = textbookService.getById(12L);

        assertThat(result.getStatus()).isEqualTo(Textbook.TextbookStatus.SOLD_OUT);
        verify(textbookRepository).save(textbook);
    }
}
