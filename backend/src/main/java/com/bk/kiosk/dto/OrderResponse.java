package com.bk.kiosk.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.bk.kiosk.entity.OrderStatus;

public record OrderResponse(
    Long id, String orderNumber, OrderStatus status,
    BigDecimal totalAmount, LocalDateTime createdAt,
    List<OrderItemResponse> items
) {}