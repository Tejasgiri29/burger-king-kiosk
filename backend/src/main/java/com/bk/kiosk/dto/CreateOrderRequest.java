package com.bk.kiosk.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public record CreateOrderRequest(
    @NotEmpty List<OrderItemRequest> items
) {}