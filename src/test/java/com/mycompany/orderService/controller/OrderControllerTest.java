package com.mycompany.orderService.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.orderService.dto.OrderDTO;
import com.mycompany.orderService.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * TEST UNITAIRE DU OrderController
 */

@ExtendWith(SpringExtension.class)
@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    // ==============================================================
    // TEST GET /orders
    // ==============================================================
    @Test
    void testGetAllOrders() throws Exception {
        Mockito.when(orderService.getAllOrders())
                .thenReturn(List.of(
                        new OrderDTO(1L, LocalDate.of(2025,1,1), "PENDING", 100.0, List.of()),
                        new OrderDTO(2L, LocalDate.of(2025,1,2), "PAID", 250.0, List.of())
                ));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id_order").value(1))
                .andExpect(jsonPath("$[1].id_order").value(2));
    }

    // ==============================================================
    // TEST GET /orders/{id}
    // ==============================================================
    @Test
    void testGetOrderById() throws Exception {
        OrderDTO order = new OrderDTO(1L, LocalDate.of(2025,1,1), "PENDING", 100.0, List.of());

        Mockito.when(orderService.getOrderById(1L)).thenReturn(order);

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_order").value(1))
                .andExpect(jsonPath("$.total_amount").value(100.0))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    // ==============================================================
    // TEST POST /orders
    // ==============================================================
    @Test
    void testCreateOrder() throws Exception {
        OrderDTO input = new OrderDTO(null, LocalDate.of(2025,2,1), "PENDING", 150.0, List.of());
        OrderDTO output = new OrderDTO(1L, LocalDate.of(2025,2,1), "PENDING", 150.0, List.of());

        Mockito.when(orderService.addOrder(any(OrderDTO.class))).thenReturn(output);

        mockMvc.perform(
                        post("/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_order").value(1))
                .andExpect(jsonPath("$.total_amount").value(150.0))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    // ==============================================================
    // TEST DELETE /orders/{id}
    // ==============================================================
    @Test
    void testDeleteOrder() throws Exception {
        mockMvc.perform(delete("/orders/1"))
                .andExpect(status().isOk());

        Mockito.verify(orderService).deleteOrder(1L);
    }
}
