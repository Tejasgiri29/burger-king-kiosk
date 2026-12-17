package com.bk.kiosk.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bk.kiosk.dto.CreateOrderRequest;
import com.bk.kiosk.dto.OrderItemRequest;
import com.bk.kiosk.dto.OrderItemResponse;
import com.bk.kiosk.dto.OrderResponse;
import com.bk.kiosk.entity.MenuItem;
import com.bk.kiosk.entity.Order;
import com.bk.kiosk.entity.OrderItem;
import com.bk.kiosk.entity.OrderStatus;
import com.bk.kiosk.exception.BusinessException;
import com.bk.kiosk.exception.ResourceNotFoundException;
import com.bk.kiosk.repository.MenuItemRepository;
import com.bk.kiosk.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepo;
    private final MenuItemRepository itemRepo;

    public OrderResponse createOrder(CreateOrderRequest req) {
        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .status(OrderStatus.PENDING_PAYMENT)
                .createdAt(LocalDateTime.now())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest ir : req.items()) {
            MenuItem mi = itemRepo.findById(ir.menuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Menu item not found: " + ir.menuItemId()));

            if (!mi.isAvailable()) {
                throw new BusinessException("Item unavailable: " + mi.getName());
            }

            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .menuItem(mi)
                    .quantity(ir.quantity())
                    .unitPrice(mi.getPrice())
                    .specialInstructions(ir.specialInstructions())
                    .build();

            order.getItems().add(oi);
            total = total.add(mi.getPrice().multiply(BigDecimal.valueOf(ir.quantity())));
        }

        order.setTotalAmount(total);
        Order saved = orderRepo.save(order);
        return toResponse(saved);
    }

    public OrderResponse getByOrderNumber(String orderNumber) {
        return orderRepo.findByOrderNumber(orderNumber)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + orderNumber));
    }

    public List<OrderResponse> getByStatus(OrderStatus status) {
        return orderRepo.findByStatusOrderByCreatedAtAsc(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void updateStatus(Long id, OrderStatus status) {
        Order o = orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        o.setStatus(status);
        if (status == OrderStatus.COMPLETED) {
            o.setCompletedAt(LocalDateTime.now());
        }
    }

    private String generateOrderNumber() {
        return "BK-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + String.format("%04d", System.currentTimeMillis() % 10000);
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getId(),
                        i.getMenuItem().getName(),
                        i.getQuantity(),
                        i.getUnitPrice(),
                        i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())),
                        i.getSpecialInstructions()
                ))
                .toList();

        return new OrderResponse(
                o.getId(), o.getOrderNumber(), o.getStatus(),
                o.getTotalAmount(), o.getCreatedAt(), items
        );
    }

    public OrderResponse getById(Long id) {
    return orderRepo.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }
}