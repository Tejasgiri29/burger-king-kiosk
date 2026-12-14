package com.bk.kiosk.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bk.kiosk.entity.MenuItem;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByCategoryIdAndAvailableTrue(Long categoryId);
    List<MenuItem> findByAvailableTrue();
}