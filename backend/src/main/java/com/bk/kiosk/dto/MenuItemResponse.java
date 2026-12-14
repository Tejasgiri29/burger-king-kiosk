package com.bk.kiosk.dto;

import java.math.BigDecimal;

public record MenuItemResponse(
    Long id, String name, String description, String imageUrl,
    BigDecimal price, boolean available, Long categoryId
) {}