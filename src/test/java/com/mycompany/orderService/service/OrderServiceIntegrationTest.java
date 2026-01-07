package com.mycompany.orderService.service;

import com.mycompany.orderService.ProductClient;
import com.mycompany.orderService.dao.impl.OrderDAO;
import com.mycompany.orderService.dao.impl.OrderLineDAO;
import com.mycompany.orderService.dto.OrderDTO;
import com.mycompany.orderService.dto.OrderLineDTO;
import com.mycompany.orderService.entity.Order;
import com.mycompany.orderService.entity.OrderLine;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;
import java.util.List;

@SpringBootTest
public class OrderServiceIntegrationTest {

    // 🔹 On teste le service réel
    @Autowired
    private OrderService orderService;

    // 🔹 On mocke les DAO et le client externe
    @MockBean
    private OrderDAO orderDAO;

    @MockBean
    private OrderLineDAO orderLineDAO;

    @MockBean
    private ProductClient productClient;

    @Test
    void testAddOrder_withOrderLines() {
        // ================================
        // 1️⃣ Création d'un DTO à envoyer
        // ================================
        OrderDTO orderDTO = OrderDTO.builder()
                .date(LocalDate.now())
                .status("PENDING")
                .total_amount(200.0)
                .orderLines(List.of(
                        OrderLineDTO.builder().productId(1L).quantity(2).unitPrice(50.0).build(),
                        OrderLineDTO.builder().productId(2L).quantity(1).unitPrice(100.0).build()
                ))
                .build();

        // =========================================
        // 2️⃣ Mock du DAO pour sauvegarder la commande
        // =========================================
        Order savedOrder = Order.builder()
                .idOrder(1L) // On simule un ID généré par la base
                .date(orderDTO.getDate())
                .status(orderDTO.getStatus())
                .totalAmount(orderDTO.getTotal_amount())
                .build();

        Mockito.when(orderDAO.save(Mockito.any(Order.class))).thenReturn(savedOrder);

        // =========================================
        // 3️⃣ Mock du DAO pour les lignes de commande
        // =========================================
        Mockito.when(orderLineDAO.save(Mockito.any(OrderLine.class)))
                .thenAnswer(invocation -> {
                    // On simule que chaque ligne reçoit un ID unique
                    OrderLine line = invocation.getArgument(0);
                    line.setIdOrderLine((long) (Math.random() * 1000));
                    return line;
                });

        // =========================================
        // 4️⃣ Mock du ProductClient (externe)
        // =========================================
        // On simule que le stock est toujours suffisant
        Mockito.doNothing().when(productClient).decreaseStock(Mockito.anyLong(), Mockito.anyInt());

        // =========================================
        // 5️⃣ Appel réel du service
        // =========================================
        OrderDTO result = orderService.addOrder(orderDTO);

        // =========================================
        // 6️⃣ Vérifications
        // =========================================
        Assertions.assertNotNull(result.getId_order(), "La commande doit avoir un ID généré");
        Assertions.assertEquals(2, result.getOrderLines().size(), "La commande doit contenir 2 lignes");
        Assertions.assertEquals(200.0, result.getTotal_amount(), "Le montant total doit correspondre");
    }

    @Test
    void testGetOrderById() {
        // 🔹 Mock de la commande retournée par le DAO
        Order order = Order.builder()
                .idOrder(1L)
                .date(LocalDate.now())
                .status("PENDING")
                .totalAmount(200.0)
                .orderLines(List.of())
                .build();

        Mockito.when(orderDAO.findById(1L)).thenReturn(java.util.Optional.of(order));

        // 🔹 Appel du service
        OrderDTO result = orderService.getOrderById(1L);

        // 🔹 Vérifications
        Assertions.assertEquals(1L, result.getId_order());
        Assertions.assertEquals(200.0, result.getTotal_amount());
    }

    @Test
    void testGetAllOrders() {
        // 🔹 Mock de plusieurs commandes
        Order order1 = Order.builder().idOrder(1L).totalAmount(100.0).build();
        Order order2 = Order.builder().idOrder(2L).totalAmount(150.0).build();

        Mockito.when(orderDAO.findAll()).thenReturn(List.of(order1, order2));

        // 🔹 Appel du service
        List<OrderDTO> results = orderService.getAllOrders();

        // 🔹 Vérifications
        Assertions.assertEquals(2, results.size());
        Assertions.assertEquals(1L, results.get(0).getId_order());
        Assertions.assertEquals(2L, results.get(1).getId_order());
    }

    @Test
    void testDeleteOrder() {
        // 🔹 Mock d'une commande avec des lignes
        OrderLine line = OrderLine.builder().idOrderLine(10L).build();
        Order order = Order.builder()
                .idOrder(1L)
                .orderLines(List.of(line))
                .build();

        Mockito.when(orderDAO.findById(1L)).thenReturn(java.util.Optional.of(order));

        // 🔹 Appel du service
        orderService.deleteOrder(1L);

        // 🔹 Vérifie que les DAOs ont bien été appelés
        Mockito.verify(orderLineDAO).deleteById(10L);
        Mockito.verify(orderDAO).deleteById(1L);
    }
}
