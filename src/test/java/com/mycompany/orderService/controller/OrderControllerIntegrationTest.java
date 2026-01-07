package com.mycompany.orderService.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.orderService.ProductClient;
import com.mycompany.orderService.dto.OrderDTO;
import com.mycompany.orderService.dto.OrderLineDTO;
import com.mycompany.orderService.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.doNothing;


/**
 * TEST D'INTEGRATION POUR ORDERCONTROLLER
 * ------------------------------------------------------
 * - Utilise ta vraie base MySQL
 * - Chaque test est @Transactional : rollback à la fin
 * - ProductClient est mocké pour éviter de dépendre du service externe
 */

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
public class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderService orderService;

    // ================================
    // 🔹 MOCK DU PRODUCTCLIENT
    // ================================
    @MockBean
    private ProductClient productClient;

    @BeforeEach
    void setup() {
        // On simule que decreaseStock réussit toujours
        doNothing().when(productClient).decreaseStock(anyLong(), anyInt());

    }

    // ==============================================================

    @Test
    void testCreateAndGetOrder() throws Exception {

        OrderLineDTO line = OrderLineDTO.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(50.0)
                .build();

        OrderDTO inputOrder = OrderDTO.builder()
                .date(LocalDate.now())
                .status("EN_COURS")
                .total_amount(100.0)
                .orderLines(List.of(line))
                .build();

        String jsonContent = objectMapper.writeValueAsString(inputOrder);

        // Créer la commande via POST /orders
        String response = mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EN_COURS"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        OrderDTO createdOrder = objectMapper.readValue(response, OrderDTO.class);
        Long orderId = createdOrder.getId_order();

        // Vérifier GET /orders/{id}
        mockMvc.perform(get("/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_order").value(orderId))
                .andExpect(jsonPath("$.total_amount").value(100.0))
                .andExpect(jsonPath("$.orderLines[0].productId").value(1L));
    }

    @Test
    void testGetAllOrders() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testDeleteOrder() throws Exception {

        // Créer une commande via le service
        OrderDTO order = OrderDTO.builder()
                .date(LocalDate.now())
                .status("EN_COURS")
                .total_amount(50.0)
                .orderLines(List.of())
                .build();

        OrderDTO savedOrder = orderService.addOrder(order);

        // Supprimer via DELETE /orders/{id}
        mockMvc.perform(delete("/orders/" + savedOrder.getId_order()))
                .andExpect(status().isOk());

        // Vérifier que GET renvoie 404 Not Found
        mockMvc.perform(get("/orders/" + savedOrder.getId_order()))
                .andExpect(status().isNotFound());
    }
}
