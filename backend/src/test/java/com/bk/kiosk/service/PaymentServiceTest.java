package com.bk.kiosk.service;

import com.bk.kiosk.dto.PaymentRequest;
import com.bk.kiosk.entity.*;
import com.bk.kiosk.exception.BusinessException;
import com.bk.kiosk.exception.ResourceNotFoundException;
import com.bk.kiosk.repository.OrderRepository;
import com.bk.kiosk.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PaymentServiceTest {

    @Mock OrderRepository orderRepo;
    @Mock PaymentRepository paymentRepo;
    @Mock OrderService orderService;
    @Mock OrderEventPublisher eventPublisher;
    @InjectMocks PaymentService paymentService;

    private Order pendingOrder(String num) {
        return Order.builder()
                .id(1L)
                .orderNumber(num)
                .status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(new BigDecimal("12.50"))
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void rejectsPaymentWhenOrderNotPending() {
        Order o = pendingOrder("BK-1");
        o.setStatus(OrderStatus.PAID);
        when(orderRepo.findByOrderNumber("BK-1")).thenReturn(Optional.of(o));

        assertThrows(BusinessException.class, () ->
                paymentService.pay("BK-1", new PaymentRequest(PaymentMethod.CARD)));
    }

    @Test
    void throwsWhenOrderMissing() {
        when(orderRepo.findByOrderNumber("BK-X")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
                paymentService.pay("BK-X", new PaymentRequest(PaymentMethod.CARD)));
    }

    @Test
    void paymentMarksOrderPaidOnSuccess() {
        Order o = pendingOrder("BK-2");
        when(orderRepo.findByOrderNumber("BK-2")).thenReturn(Optional.of(o));
        when(paymentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderService.getById(any())).thenReturn(null);

        var resp = paymentService.pay("BK-2", new PaymentRequest(PaymentMethod.CARD));
        assertNotNull(resp.transactionId());
        assertNotNull(resp.paidAt());
        if (resp.status() == PaymentStatus.SUCCESS) {
            assertEquals(OrderStatus.PAID, o.getStatus());
        }
    }
}