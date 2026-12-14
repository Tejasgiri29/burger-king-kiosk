package com.bk.kiosk.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bk.kiosk.dto.PaymentRequest;
import com.bk.kiosk.dto.PaymentResponse;
import com.bk.kiosk.entity.Order;
import com.bk.kiosk.entity.OrderStatus;
import com.bk.kiosk.entity.Payment;
import com.bk.kiosk.entity.PaymentStatus;
import com.bk.kiosk.exception.BusinessException;
import com.bk.kiosk.exception.ResourceNotFoundException;
import com.bk.kiosk.repository.OrderRepository;
import com.bk.kiosk.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final OrderRepository orderRepo;
    private final PaymentRepository paymentRepo;

    public PaymentResponse pay(String orderNumber, PaymentRequest req) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + orderNumber));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("Order is not awaiting payment");
        }

        // Mock payment gateway: 95% success
        boolean success = Math.random() > 0.05;

        Payment payment = Payment.builder()
                .order(order)
                .method(req.method())
                .status(success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED)
                .transactionId(UUID.randomUUID().toString())
                .amount(order.getTotalAmount())
                .paidAt(LocalDateTime.now())
                .build();

        paymentRepo.save(payment);

        if (success) {
            order.setStatus(OrderStatus.PAID);
        }

        return new PaymentResponse(
                order.getOrderNumber(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getAmount(),
                payment.getPaidAt()
        );
    }
}