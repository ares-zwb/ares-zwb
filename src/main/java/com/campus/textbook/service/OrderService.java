package com.campus.textbook.service;

import com.campus.textbook.entity.*;
import com.campus.textbook.repository.OrderRepository;
import com.campus.textbook.repository.TextbookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    public Page<Order> findAdminOrders(Order.OrderStatus status, Pageable pageable) {
        Page<Order> page = status != null
                ? orderRepository.findAllByStatus(status, pageable)
                : orderRepository.findAll(pageable);
        return hydrateOrderItems(page, pageable);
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
                throw new RuntimeException("鏁欐潗[" + tb.getName() + "]搴撳瓨涓嶈冻");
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
            throw new RuntimeException("璁㈠崟鐘舵€佷笉鍏佽浠樻");
        }
        order.setStatus(Order.OrderStatus.PAID);
        order.setPayTime(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Transactional
    public Order ship(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getStatus() != Order.OrderStatus.PAID) {
            throw new RuntimeException("只能发货已支付订单");
        }
        order.setStatus(Order.OrderStatus.SHIPPED);
        return orderRepository.save(order);
    }

    @Transactional
    public Order complete(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getStatus() != Order.OrderStatus.PAID && order.getStatus() != Order.OrderStatus.SHIPPED) {
            throw new RuntimeException("璁㈠崟鐘舵€佷笉鍏佽瀹屾垚");
        }
        order.setStatus(Order.OrderStatus.COMPLETED);
        order.setCompleteTime(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancel(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("只能取消待支付订单");
        }
        restoreReservedInventory(order);
        order.setStatus(Order.OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteByAdmin(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (shouldRestoreInventoryBeforeDelete(order.getStatus())) {
            restoreReservedInventory(order);
        }
        orderRepository.delete(order);
    }

    @Transactional
    public void deleteByUser(Long orderId, User user) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        boolean isBuyer = order.getBuyer() != null && order.getBuyer().getId().equals(user.getId());
        boolean isSeller = order.getSeller() != null && order.getSeller().getId().equals(user.getId());
        if (!isBuyer && !isSeller) {
            throw new RuntimeException("无权限操作该订单");
        }
        if (order.getStatus() != Order.OrderStatus.COMPLETED && order.getStatus() != Order.OrderStatus.CANCELLED) {
            throw new RuntimeException("仅已完成或已取消的订单可删除");
        }
        orderRepository.delete(order);
    }

    public Page<Order> findByBuyer(User buyer, Order.OrderStatus status, Pageable pageable) {
        Page<Order> page = status != null
                ? orderRepository.findByBuyerAndStatus(buyer, status, pageable)
                : orderRepository.findByBuyer(buyer, pageable);
        return hydrateOrderItems(page, pageable);
    }

    public Page<Order> findBySeller(User seller, Order.OrderStatus status, Pageable pageable) {
        Page<Order> page = status != null
                ? orderRepository.findBySellerAndStatus(seller, status, pageable)
                : orderRepository.findBySeller(seller, pageable);
        return hydrateOrderItems(page, pageable);
    }

    public BigDecimal getSellerRevenue(User seller) {
        return orderRepository.sumAmountBySellerAndStatus(seller, Order.OrderStatus.COMPLETED);
    }

    private Page<Order> hydrateOrderItems(Page<Order> page, Pageable pageable) {
        if (page.isEmpty()) {
            return page;
        }

        List<Long> orderIds = page.getContent().stream()
                .map(Order::getId)
                .toList();
        Map<Long, Order> hydratedOrderMap = new HashMap<>();
        for (Order order : orderRepository.findAllWithItemsByIdIn(orderIds)) {
            hydratedOrderMap.put(order.getId(), order);
        }

        List<Order> hydratedOrders = page.getContent().stream()
                .map(order -> hydratedOrderMap.getOrDefault(order.getId(), order))
                .toList();
        return new PageImpl<>(hydratedOrders, pageable, page.getTotalElements());
    }

    private boolean shouldRestoreInventoryBeforeDelete(Order.OrderStatus status) {
        return status == Order.OrderStatus.PENDING
                || status == Order.OrderStatus.PAID
                || status == Order.OrderStatus.SHIPPED;
    }

    private void restoreReservedInventory(Order order) {
        for (OrderItem item : order.getItems()) {
            Textbook tb = item.getTextbook();
            if (tb == null) {
                continue;
            }
            tb.setQuantity(tb.getQuantity() + item.getQuantity());
            if (tb.getStatus() == Textbook.TextbookStatus.SOLD_OUT) {
                tb.setStatus(Textbook.TextbookStatus.APPROVED);
            }
            textbookRepository.save(tb);
        }
    }

    public record OrderItemDto(Long textbookId, Integer quantity) {}
}
