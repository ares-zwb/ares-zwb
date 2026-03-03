package com.campus.textbook.service;

import com.campus.textbook.entity.*;
import com.campus.textbook.repository.OrderRepository;
import com.campus.textbook.repository.TextbookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final TextbookRepository textbookRepository;

    public OrderService(OrderRepository orderRepository, TextbookRepository textbookRepository) {
        this.orderRepository = orderRepository;
        this.textbookRepository = textbookRepository;
    }

    public Order getById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public Order getByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo).orElse(null);
    }

    @Transactional
    public Order create(User buyer, User seller, List<OrderItemDto> items, String address, String contactPhone, String remark) {
        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setBuyer(buyer);
        order.setSeller(seller);
        order.setDeliveryAddress(address);
        order.setContactPhone(contactPhone);
        order.setRemark(remark);
        order.setStatus(Order.OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemDto dto : items) {
            Textbook tb = textbookRepository.findById(dto.textbookId).orElseThrow(() -> new RuntimeException("教材不存在"));
            if (tb.getStatus() != Textbook.TextbookStatus.APPROVED) {
                throw new RuntimeException("教材[" + tb.getName() + "]已下架");
            }
            if (tb.getQuantity() < dto.quantity) {
                throw new RuntimeException("教材[" + tb.getName() + "]库存不足");
            }
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setTextbook(tb);
            item.setQuantity(dto.quantity);
            item.setPrice(tb.getPrice());
            item.setSubtotal(tb.getPrice().multiply(BigDecimal.valueOf(dto.quantity)));
            order.getItems().add(item);
            total = total.add(item.getSubtotal());
            tb.setQuantity(tb.getQuantity() - dto.quantity);
            if (tb.getQuantity() <= 0) {
                tb.setStatus(Textbook.TextbookStatus.SOLD_OUT);
            }
            textbookRepository.save(tb);
        }
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    @Transactional
    public Order pay(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("订单状态不允许付款");
        }
        order.setStatus(Order.OrderStatus.PAID);
        order.setPayTime(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Transactional
    public Order ship(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getStatus() != Order.OrderStatus.PAID) {
            throw new RuntimeException("只能发货已付款订单");
        }
        order.setStatus(Order.OrderStatus.SHIPPED);
        return orderRepository.save(order);
    }

    @Transactional
    public Order complete(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getStatus() != Order.OrderStatus.PAID && order.getStatus() != Order.OrderStatus.SHIPPED) {
            throw new RuntimeException("订单状态不允许完成");
        }
        order.setStatus(Order.OrderStatus.COMPLETED);
        order.setCompleteTime(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancel(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("只能取消待付款订单");
        }
        for (OrderItem item : order.getItems()) {
            Textbook tb = item.getTextbook();
            tb.setQuantity(tb.getQuantity() + item.getQuantity());
            if (tb.getStatus() == Textbook.TextbookStatus.SOLD_OUT) {
                tb.setStatus(Textbook.TextbookStatus.APPROVED);
            }
            textbookRepository.save(tb);
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    public Page<Order> findByBuyer(User buyer, Order.OrderStatus status, Pageable pageable) {
        if (status != null) {
            return orderRepository.findByBuyerAndStatus(buyer, status, pageable);
        }
        return orderRepository.findByBuyer(buyer, pageable);
    }

    public Page<Order> findBySeller(User seller, Order.OrderStatus status, Pageable pageable) {
        if (status != null) {
            return orderRepository.findBySellerAndStatus(seller, status, pageable);
        }
        return orderRepository.findBySeller(seller, pageable);
    }

    public BigDecimal getSellerRevenue(User seller) {
        return orderRepository.sumAmountBySellerAndStatus(seller, Order.OrderStatus.COMPLETED);
    }

    public record OrderItemDto(Long textbookId, Integer quantity) {}
}
