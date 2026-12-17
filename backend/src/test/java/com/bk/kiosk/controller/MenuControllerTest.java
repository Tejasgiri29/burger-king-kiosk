package com.bk.kiosk.controller;

import com.bk.kiosk.dto.MenuItemResponse;
import com.bk.kiosk.entity.Category;
import com.bk.kiosk.security.JwtAuthFilter;
import com.bk.kiosk.security.JwtService;
import com.bk.kiosk.service.MenuService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = MenuController.class)
@AutoConfigureMockMvc(addFilters = false)
class MenuControllerTest {

    @Autowired MockMvc mvc;

    @MockitoBean MenuService menuService;
    @MockitoBean JwtService jwtService;
    @MockitoBean JwtAuthFilter jwtAuthFilter;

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