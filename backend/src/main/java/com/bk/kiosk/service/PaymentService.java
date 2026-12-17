package com.bk.kiosk.service;

import com.bk.kiosk.dto.PaymentRequest;
import com.bk.kiosk.dto.PaymentResponse;
import com.bk.kiosk.entity.*;
import com.bk.kiosk.exception.BusinessException;
import com.bk.kiosk.exception.ResourceNotFoundException;
import com.bk.kiosk.repository.OrderRepository;
import com.bk.kiosk.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final OrderRepository orderRepo;
    private final PaymentRepository paymentRepo;
    private final OrderService orderService;
    private final OrderEventPublisher eventPublisher;

    public PaymentResponse pay(String orderNumber, PaymentRequest req) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + orderNumber));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("Order is not awaiting payment");
        }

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
            eventPublisher.publish(orderService.getById(order.getId()));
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