package com.bk.kiosk.service;

import com.bk.kiosk.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderEventPublisher {

    private final SimpMessagingTemplate template;

    public void publish(OrderResponse order) {
        template.convertAndSend("/topic/orders", order);
    }
}