package com.bk.kiosk.dto;

import com.bk.kiosk.entity.PaymentMethod;

import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
    @NotNull PaymentMethod method
) {}