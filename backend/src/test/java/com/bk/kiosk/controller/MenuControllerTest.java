package com.bk.kiosk.controller;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bk.kiosk.dto.MenuItemResponse;
import com.bk.kiosk.entity.Category;
import com.bk.kiosk.service.MenuService;

@WebMvcTest(MenuController.class)
class MenuControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    MenuService menuService;

    @Test
    void categoriesEndpointReturns200() throws Exception {
        when(menuService.getAllCategories()).thenReturn(List.of(
                Category.builder().id(1L).name("Burgers").displayOrder(1).build()
        ));

        mvc.perform(get("/api/menu/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Burgers"));
    }

    @Test
    void itemsEndpointReturnsList() throws Exception {
        when(menuService.getItemsByCategory(1L)).thenReturn(List.of(
                new MenuItemResponse(1L, "Whopper", "desc", null,
                        new BigDecimal("6.99"), true, 1L)
        ));

        mvc.perform(get("/api/menu/categories/1/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Whopper"));
    }
}