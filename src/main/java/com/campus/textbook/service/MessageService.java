package com.campus.textbook.service;

import com.campus.textbook.entity.Message;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.MessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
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

    public List<Message> getConversationList(User user1, User user2) {
        return messageRepository.findConversationList(user1, user2);
    }

    public List<ContactPreview> listRecentContacts(User user) {
        List<Message> recentMessages = messageRepository.findRecentByUser(user);
        LinkedHashMap<Long, ContactPreview> contacts = new LinkedHashMap<>();

        for (Message message : recentMessages) {
            User contact = message.getSender().getId().equals(user.getId())
                    ? message.getReceiver()
                    : message.getSender();
            if (contact == null || contact.getId().equals(user.getId())) {
                continue;
            }
            contacts.computeIfAbsent(contact.getId(), ignored ->
                    new ContactPreview(contact, message, countUnreadFromContact(user, contact, recentMessages)));
        }

        return new ArrayList<>(contacts.values());
    }

    private long countUnreadFromContact(User user, User contact, List<Message> recentMessages) {
        return recentMessages.stream()
                .filter(message -> message.getReceiver() != null && message.getReceiver().getId().equals(user.getId()))
                .filter(message -> message.getSender() != null && message.getSender().getId().equals(contact.getId()))
                .filter(message -> Boolean.FALSE.equals(message.getRead()))
                .count();
    }

    @Transactional
    public int markConversationAsRead(User receiver, User sender) {
        return messageRepository.markConversationAsRead(receiver, sender);
    }

    public long countUnread(User receiver) {
        return messageRepository.countByReceiverAndRead(receiver, false);
    }

    public record ContactPreview(User contact, Message latestMessage, long unreadCount) {}
}
