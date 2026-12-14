package com.bk.kiosk.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long id, String menuItemName, int quantity,
    BigDecimal unitPrice, BigDecimal lineTotal, String specialInstructions
) {}