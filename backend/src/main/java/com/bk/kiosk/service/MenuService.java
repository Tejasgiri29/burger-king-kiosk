package com.bk.kiosk.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bk.kiosk.dto.MenuItemResponse;
import com.bk.kiosk.entity.Category;
import com.bk.kiosk.entity.MenuItem;
import com.bk.kiosk.exception.ResourceNotFoundException;
import com.bk.kiosk.repository.CategoryRepository;
import com.bk.kiosk.repository.MenuItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final CategoryRepository categoryRepo;
    private final MenuItemRepository itemRepo;

    public List<Category> getAllCategories() {
        return categoryRepo.findAllByOrderByDisplayOrderAsc();
    }

    public List<MenuItemResponse> getItemsByCategory(Long categoryId) {
        if (!categoryRepo.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found: " + categoryId);
        }
        return itemRepo.findByCategoryIdAndAvailableTrue(categoryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private MenuItemResponse toResponse(MenuItem m) {
        return new MenuItemResponse(
                m.getId(), m.getName(), m.getDescription(), m.getImageUrl(),
                m.getPrice(), m.isAvailable(), m.getCategory().getId()
        );
    }
}