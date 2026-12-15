package com.bk.kiosk.service;

import com.bk.kiosk.dto.CreateOrderRequest;
import com.bk.kiosk.dto.OrderItemRequest;
import com.bk.kiosk.dto.OrderResponse;
import com.bk.kiosk.entity.MenuItem;
import com.bk.kiosk.entity.OrderStatus;
import com.bk.kiosk.exception.BusinessException;
import com.bk.kiosk.exception.ResourceNotFoundException;
import com.bk.kiosk.repository.MenuItemRepository;
import com.bk.kiosk.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orderRepo;
    @Mock MenuItemRepository itemRepo;
    @InjectMocks OrderService orderService;

    private MenuItem item(Long id, String name, String price, boolean avail) {
        return MenuItem.builder()
                .id(id).name(name)
                .price(new BigDecimal(price))
                .available(avail)
                .build();
    }

    @Test
    void createsOrderWithCorrectTotal() {
        when(itemRepo.findById(1L)).thenReturn(Optional.of(item(1L, "Whopper", "6.99", true)));
        when(orderRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var req = new CreateOrderRequest(List.of(
                new OrderItemRequest(1L, 2, "no onions")
        ));

        OrderResponse res = orderService.createOrder(req);

        assertEquals(new BigDecimal("13.98"), res.totalAmount());
        assertEquals(OrderStatus.PENDING_PAYMENT, res.status());
        assertNotNull(res.orderNumber());
        assertEquals(1, res.items().size());
    }

    @Test
    void failsWhenItemNotFound() {
        when(itemRepo.findById(99L)).thenReturn(Optional.empty());

        var req = new CreateOrderRequest(List.of(
                new OrderItemRequest(99L, 1, "")
        ));

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder(req));
    }

    @Test
    void failsWhenItemUnavailable() {
        when(itemRepo.findById(1L)).thenReturn(Optional.of(item(1L, "Whopper", "6.99", false)));

        var req = new CreateOrderRequest(List.of(
                new OrderItemRequest(1L, 1, "")
        ));

        assertThrows(BusinessException.class, () -> orderService.createOrder(req));
    }

    @Test
    void getByOrderNumberThrowsWhenMissing() {
        when(orderRepo.findByOrderNumber("BK-XXX")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getByOrderNumber("BK-XXX"));
    }
}