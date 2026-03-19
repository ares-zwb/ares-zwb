package com.campus.textbook.service;

import com.campus.textbook.entity.Message;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private MessageService messageService;

    @Test
    void listRecentContacts_shouldDeduplicateByContactAndKeepLatestMessage() {
        User currentUser = new User();
        currentUser.setId(1L);

        User seller = new User();
        seller.setId(2L);
        seller.setUsername("seller");

        User merchant = new User();
        merchant.setId(3L);
        merchant.setUsername("merchant");

        Message latestFromSeller = new Message();
        latestFromSeller.setSender(seller);
        latestFromSeller.setReceiver(currentUser);
        latestFromSeller.setContent("还在吗");
        latestFromSeller.setRead(false);
        latestFromSeller.setCreateTime(LocalDateTime.of(2026, 3, 19, 20, 30));

        Message olderToSeller = new Message();
        olderToSeller.setSender(currentUser);
        olderToSeller.setReceiver(seller);
        olderToSeller.setContent("教材还有吗");
        olderToSeller.setRead(true);
        olderToSeller.setCreateTime(LocalDateTime.of(2026, 3, 19, 18, 0));

        Message latestFromMerchant = new Message();
        latestFromMerchant.setSender(currentUser);
        latestFromMerchant.setReceiver(merchant);
        latestFromMerchant.setContent("想咨询库存");
        latestFromMerchant.setRead(true);
        latestFromMerchant.setCreateTime(LocalDateTime.of(2026, 3, 19, 19, 0));

        when(messageRepository.findRecentByUser(currentUser))
                .thenReturn(List.of(latestFromSeller, latestFromMerchant, olderToSeller));

        List<MessageService.ContactPreview> contacts = messageService.listRecentContacts(currentUser);

        assertThat(contacts).hasSize(2);
        assertThat(contacts.get(0).contact().getId()).isEqualTo(2L);
        assertThat(contacts.get(0).latestMessage().getContent()).isEqualTo("还在吗");
        assertThat(contacts.get(0).unreadCount()).isEqualTo(1);
        assertThat(contacts.get(1).contact().getId()).isEqualTo(3L);
        assertThat(contacts.get(1).latestMessage().getContent()).isEqualTo("想咨询库存");
    }
}
