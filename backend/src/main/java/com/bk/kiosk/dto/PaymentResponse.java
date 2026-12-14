package com.bk.kiosk.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bk.kiosk.entity.PaymentStatus;

public record PaymentResponse(
    String orderNumber, PaymentStatus status,
    String transactionId, BigDecimal amount, LocalDateTime paidAt
) {}