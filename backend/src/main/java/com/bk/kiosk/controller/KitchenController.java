package com.bk.kiosk.controller;

import com.bk.kiosk.dto.OrderResponse;
import com.bk.kiosk.entity.OrderStatus;
import com.bk.kiosk.service.OrderEventPublisher;
import com.bk.kiosk.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kitchen")
@RequiredArgsConstructor
public class KitchenController {

    private final OrderService orderService;
    private final OrderEventPublisher eventPublisher;

    @GetMapping("/orders")
    public List<OrderResponse> queue(@RequestParam OrderStatus status) {
        return orderService.getByStatus(status);
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<Void> update(@PathVariable Long id,
                                       @RequestParam OrderStatus status) {
        orderService.updateStatus(id, status);
        eventPublisher.publish(orderService.getById(id));
        return ResponseEntity.noContent().build();
    }
}