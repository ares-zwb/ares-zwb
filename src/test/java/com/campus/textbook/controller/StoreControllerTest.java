package com.campus.textbook.controller;

import com.campus.textbook.entity.Store;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.UserRepository;
import com.campus.textbook.service.StoreService;
import com.campus.textbook.service.TextbookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.ui.ConcurrentModel;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreControllerTest {

    @Mock
    private StoreService storeService;

    @Mock
    private TextbookService textbookService;

    @Mock
    private UserRepository userRepository;

    @Test
    void detail_shouldRenderStorePageWhenStoreExists() {
        StoreController controller = new StoreController(storeService, textbookService, userRepository);
        User merchant = new User();
        merchant.setId(9L);
        merchant.setUsername("merchant");

        Store store = new Store();
        store.setId(1L);
        store.setMerchant(merchant);
        store.setStoreName("知行教材书屋");

        Textbook textbook = new Textbook();
        textbook.setId(3L);
        textbook.setName("数据结构");

        when(storeService.getByMerchantId(9L)).thenReturn(store);
        when(textbookService.findBySeller(merchant, Textbook.TextbookStatus.APPROVED, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(textbook)));

        ConcurrentModel model = new ConcurrentModel();
        String view = controller.detail(9L, 0, model);

        assertThat(view).isEqualTo("store/detail");
        assertThat(model.getAttribute("store")).isEqualTo(store);
        assertThat(model.getAttribute("textbooks")).isInstanceOf(PageImpl.class);
        verify(textbookService).findBySeller(merchant, Textbook.TextbookStatus.APPROVED, PageRequest.of(0, 10));
    }

    @Test
    void detail_shouldRedirectWhenStoreMissing() {
        StoreController controller = new StoreController(storeService, textbookService, userRepository);
        when(storeService.getByMerchantId(404L)).thenReturn(null);

        String view = controller.detail(404L, 0, new ConcurrentModel());

        assertThat(view).isEqualTo("redirect:/textbook/list");
    }
}
