package com.mycompany.orderService.service;

import com.mycompany.orderService.ProductClient;
import com.mycompany.orderService.dao.impl.OrderDAO;
import com.mycompany.orderService.dao.impl.OrderLineDAO;
import com.mycompany.orderService.dto.OrderDTO;
import com.mycompany.orderService.dto.OrderLineDTO;
import com.mycompany.orderService.entity.Order;
import com.mycompany.orderService.entity.OrderLine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderDAO orderDAO;  // Mock du DAO pour simuler la base de données des commandes

    @Mock
    private OrderLineDAO orderLineDAO;  // Mock du DAO pour simuler la base de données des lignes de commande

    @Mock
    private ProductClient productClient;  // Mock du client pour appeler ProductService (diminution du stock)

    @InjectMocks
    private OrderService orderService;  // L’objet testé, avec ses dépendances injectées automatiquement

    private Order order;
    private OrderLine line1;
    private OrderLine line2;
    private OrderDTO orderDTO;

    @BeforeEach
    void setUp() {
        // Création d'une commande fictive
        order = Order.builder()
                .idOrder(1L)
                .date(LocalDate.now())
                .status("EN_COURS")
                .totalAmount(300.0)
                .build();

        // Création de deux lignes de commande fictives
        line1 = OrderLine.builder()
                .idOrderLine(1L)
                .productId(101L)
                .quantity(2)
                .unitPrice(50.0)
                .order(order)
                .build();

        line2 = OrderLine.builder()
                .idOrderLine(2L)
                .productId(102L)
                .quantity(4)
                .unitPrice(50.0)
                .order(order)
                .build();

        order.setOrderLines(Arrays.asList(line1, line2));

        // Création du DTO correspondant à envoyer à addOrder
        orderDTO = OrderDTO.builder()
                .date(order.getDate())
                .status(order.getStatus())
                .total_amount(order.getTotalAmount())
                .orderLines(Arrays.asList(
                        OrderLineDTO.builder().productId(101L).quantity(2).unitPrice(50.0).build(),
                        OrderLineDTO.builder().productId(102L).quantity(4).unitPrice(50.0).build()
                ))
                .build();
    }

    @Test
    void testAddOrderSuccess() {
        // On simule la sauvegarde de la commande et des lignes de commande
        when(orderDAO.save(any(Order.class))).thenReturn(order);
        when(orderLineDAO.save(any(OrderLine.class))).thenReturn(line1).thenReturn(line2);

        // Appel de la méthode testée
        OrderDTO result = orderService.addOrder(orderDTO);

        // Vérification que la commande a été créée correctement
        assertNotNull(result);
        assertEquals(2, result.getOrderLines().size());  // Vérifie que les lignes ont été ajoutées

        // Vérifie que ProductClient a été appelé pour chaque ligne de commande
        verify(productClient, times(2)).decreaseStock(anyLong(), anyInt());

        // Vérifie que les DAO ont été appelés correctement
        verify(orderDAO, times(1)).save(any(Order.class));
        verify(orderLineDAO, times(2)).save(any(OrderLine.class));
    }

    @Test
    void testGetOrderByIdFound() {
        // Simule la récupération d'une commande existante
        when(orderDAO.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(order.getIdOrder(), result.getId_order());
    }

    @Test
    void testGetOrderByIdNotFound() {
        // Simule une commande inexistante
        when(orderDAO.findById(1L)).thenReturn(Optional.empty());

        // Vérifie que l'appel lance bien une exception
        assertThrows(RuntimeException.class, () -> orderService.getOrderById(1L));
    }

    @Test
    void testGetAllOrders() {
        // Simule la récupération de toutes les commandes
        when(orderDAO.findAll()).thenReturn(List.of(order));

        List<OrderDTO> result = orderService.getAllOrders();

        // Vérifie que la liste retournée contient la commande simulée
        assertEquals(1, result.size());
        assertEquals(order.getIdOrder(), result.get(0).getId_order());
    }

    @Test
    void testDeleteOrderSuccess() {
        // Simule la récupération d'une commande existante
        when(orderDAO.findById(1L)).thenReturn(Optional.of(order));

        // Simule la suppression des lignes et de la commande
        doNothing().when(orderLineDAO).deleteById(anyLong());
        doNothing().when(orderDAO).deleteById(1L);

        // Appel de la méthode testée
        orderService.deleteOrder(1L);

        // Vérifie que chaque ligne a été supprimée
        verify(orderLineDAO, times(2)).deleteById(anyLong());

        // Vérifie que la commande a été supprimée
        verify(orderDAO, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteOrderNotFound() {
        // Simule une commande inexistante
        when(orderDAO.findById(1L)).thenReturn(Optional.empty());

        // Vérifie que l'appel lance bien une exception
        assertThrows(RuntimeException.class, () -> orderService.deleteOrder(1L));
    }
}
