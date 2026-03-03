package com.campus.textbook.service;

import com.campus.textbook.entity.Message;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.MessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Transactional
    public Message send(User sender, User receiver, String content, Textbook relatedTextbook) {
        Message m = new Message();
        m.setSender(sender);
        m.setReceiver(receiver);
        m.setContent(content);
        m.setRelatedTextbook(relatedTextbook);
        return messageRepository.save(m);
    }

    public Page<Message> getMyMessages(User user, Pageable pageable) {
        return messageRepository.findByUser(user, pageable);
    }

    public Page<Message> getConversation(User user1, User user2, Pageable pageable) {
        return messageRepository.findConversation(user1, user2, pageable);
    }

    public List<Message> getConversationList(User user1, User user2) {
        return messageRepository.findConversationList(user1, user2);
    }

    @Transactional
    public void markAsRead(Long messageId, User receiver) {
        messageRepository.findById(messageId).ifPresent(m -> {
            if (m.getReceiver().getId().equals(receiver.getId())) {
                m.setRead(true);
                messageRepository.save(m);
            }
        });
    }

    public long countUnread(User receiver) {
        return messageRepository.countByReceiverAndRead(receiver, false);
    }
}
