package com.campus.textbook.service;

import com.campus.textbook.entity.Order;
import com.campus.textbook.entity.OrderItem;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.OrderRepository;
import com.campus.textbook.repository.TextbookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private TextbookRepository textbookRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void deleteByAdmin_shouldRestoreInventoryForPendingOrder() {
        Textbook textbook = new Textbook();
        textbook.setId(5L);
        textbook.setQuantity(0);
        textbook.setStatus(Textbook.TextbookStatus.SOLD_OUT);

        OrderItem item = new OrderItem();
        item.setTextbook(textbook);
        item.setQuantity(2);

        Order order = new Order();
        order.setId(9L);
        order.setStatus(Order.OrderStatus.PENDING);
        order.getItems().add(item);

        when(orderRepository.findById(9L)).thenReturn(Optional.of(order));

        orderService.deleteByAdmin(9L);

        assertThat(textbook.getQuantity()).isEqualTo(2);
        assertThat(textbook.getStatus()).isEqualTo(Textbook.TextbookStatus.APPROVED);
        verify(textbookRepository).save(textbook);
        verify(orderRepository).delete(order);
    }

    @Test
    void deleteByAdmin_shouldNotRestoreInventoryForCancelledOrder() {
        Textbook textbook = new Textbook();
        textbook.setId(6L);
        textbook.setQuantity(4);
        textbook.setStatus(Textbook.TextbookStatus.APPROVED);

        OrderItem item = new OrderItem();
        item.setTextbook(textbook);
        item.setQuantity(1);

        Order order = new Order();
        order.setId(10L);
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.getItems().add(item);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        orderService.deleteByAdmin(10L);

        assertThat(textbook.getQuantity()).isEqualTo(4);
        verify(textbookRepository, never()).save(any(Textbook.class));
        verify(orderRepository).delete(order);
    }

    @Test
    void findAdminOrders_shouldHydrateItemsForDisplay() {
        Order pageOrder = new Order();
        pageOrder.setId(3L);

        Textbook textbook = new Textbook();
        textbook.setId(8L);
        textbook.setName("数据结构");

        OrderItem item = new OrderItem();
        item.setTextbook(textbook);
        item.setQuantity(1);

        Order hydratedOrder = new Order();
        hydratedOrder.setId(3L);
        hydratedOrder.getItems().add(item);

        when(orderRepository.findAll(PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(pageOrder), PageRequest.of(0, 10), 1));
        when(orderRepository.findAllWithItemsByIdIn(List.of(3L))).thenReturn(List.of(hydratedOrder));

        var page = orderService.findAdminOrders(null, PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getItems()).hasSize(1);
        assertThat(page.getContent().get(0).getItems().get(0).getTextbook().getName()).isEqualTo("数据结构");
    }

    @Test
    void deleteByUser_shouldDeleteCompletedOrderForParticipant() {
        User buyer = new User();
        buyer.setId(12L);

        User seller = new User();
        seller.setId(13L);

        Order order = new Order();
        order.setId(14L);
        order.setBuyer(buyer);
        order.setSeller(seller);
        order.setStatus(Order.OrderStatus.COMPLETED);

        when(orderRepository.findById(14L)).thenReturn(Optional.of(order));

        orderService.deleteByUser(14L, buyer);

        verify(orderRepository).delete(order);
        verify(textbookRepository, never()).save(any(Textbook.class));
    }

    @Test
    void deleteByUser_shouldRejectPendingOrder() {
        User buyer = new User();
        buyer.setId(15L);

        User seller = new User();
        seller.setId(16L);

        Order order = new Order();
        order.setId(17L);
        order.setBuyer(buyer);
        order.setSeller(seller);
        order.setStatus(Order.OrderStatus.PENDING);

        when(orderRepository.findById(17L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.deleteByUser(17L, buyer))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("仅已完成或已取消的订单可删除");

        verify(orderRepository, never()).delete(any(Order.class));
    }

    @Test
    void findByBuyer_shouldHydrateItemsForDisplay() {
        User buyer = new User();
        buyer.setId(7L);

        Order pageOrder = new Order();
        pageOrder.setId(4L);

        Textbook textbook = new Textbook();
        textbook.setId(11L);
        textbook.setName("鎿嶄綔绯荤粺");

        OrderItem item = new OrderItem();
        item.setTextbook(textbook);
        item.setQuantity(2);

        Order hydratedOrder = new Order();
        hydratedOrder.setId(4L);
        hydratedOrder.getItems().add(item);

        when(orderRepository.findByBuyer(buyer, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(pageOrder), PageRequest.of(0, 10), 1));
        when(orderRepository.findAllWithItemsByIdIn(List.of(4L))).thenReturn(List.of(hydratedOrder));

        var page = orderService.findByBuyer(buyer, null, PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getItems()).hasSize(1);
        assertThat(page.getContent().get(0).getItems().get(0).getTextbook().getName()).isEqualTo("鎿嶄綔绯荤粺");
    }
}
