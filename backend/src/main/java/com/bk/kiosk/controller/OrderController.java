package com.bk.kiosk.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bk.kiosk.dto.CreateOrderRequest;
import com.bk.kiosk.dto.OrderResponse;
import com.bk.kiosk.dto.PaymentRequest;
import com.bk.kiosk.dto.PaymentResponse;
import com.bk.kiosk.service.OrderService;
import com.bk.kiosk.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrder(req));
    }

    @GetMapping("/{orderNumber}")
    public OrderResponse get(@PathVariable String orderNumber) {
        return orderService.getByOrderNumber(orderNumber);
    }

    @PostMapping("/{orderNumber}/pay")
    public PaymentResponse pay(@PathVariable String orderNumber,
                               @Valid @RequestBody PaymentRequest req) {
        return paymentService.pay(orderNumber, req);
    }
}