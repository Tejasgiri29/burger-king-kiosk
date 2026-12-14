package com.bk.kiosk.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bk.kiosk.dto.MenuItemResponse;
import com.bk.kiosk.entity.Category;
import com.bk.kiosk.service.MenuService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/categories")
    public List<Category> categories() {
        return menuService.getAllCategories();
    }

    @GetMapping("/categories/{id}/items")
    public List<MenuItemResponse> items(@PathVariable Long id) {
        return menuService.getItemsByCategory(id);
    }
}