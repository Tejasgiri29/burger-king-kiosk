package com.bk.kiosk.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bk.kiosk.dto.OrderResponse;
import com.bk.kiosk.entity.OrderStatus;
import com.bk.kiosk.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/kitchen")
@RequiredArgsConstructor
public class KitchenController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public List<OrderResponse> queue(@RequestParam OrderStatus status) {
        return orderService.getByStatus(status);
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<Void> update(@PathVariable Long id,
                                       @RequestParam OrderStatus status) {
        orderService.updateStatus(id, status);
        return ResponseEntity.noContent().build();
    }
}