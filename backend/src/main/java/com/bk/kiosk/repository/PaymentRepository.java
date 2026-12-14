package com.bk.kiosk.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bk.kiosk.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderId(Long orderId);
}