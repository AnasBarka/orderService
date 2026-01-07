package com.mycompany.orderService.repository;

import com.mycompany.orderService.entity.Order;
import com.mycompany.orderService.entity.OrderLine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// ===========================
// 1️⃣ On utilise MockitoExtension pour pouvoir utiliser @Mock
// ===========================
@ExtendWith(MockitoExtension.class)
public class OrderLineRepositoryTest {

    // ===========================
    // 2️⃣ On crée un mock du repository
    // Cela permet de simuler le comportement du repository sans avoir besoin
    // d'une vraie base de données.
    // ===========================
    @Mock
    private OrderLineRepository orderLineRepository;

    // ===========================
    // 3️⃣ On prépare des objets fictifs pour les tests
    // ===========================
    private Order order1;
    private Order order2;
    private OrderLine line1;
    private OrderLine line2;
    private OrderLine line3;

    @BeforeEach
    void setUp() {
        // ---------------------------
        // 3a. Création de deux commandes fictives
        // ---------------------------
        order1 = Order.builder()
                .idOrder(1L)
                .date(LocalDate.now())
                .status("EN_COURS")
                .totalAmount(300.0)  // Montant total en Integer
                .build();

        order2 = Order.builder()
                .idOrder(2L)
                .date(LocalDate.now())
                .status("VALIDEE")
                .totalAmount(150.0)
                .build();

        // ---------------------------
        // 3b. Création de lignes de commande fictives pour chaque commande
        // ---------------------------
        line1 = OrderLine.builder()
                .idOrderLine(1L)
                .productId(101L)
                .quantity(2)
                .unitPrice(50.0) // Prix unitaire
                .order(order1) // Lien avec order1
                .build();

        line2 = OrderLine.builder()
                .idOrderLine(2L)
                .productId(102L)
                .quantity(1)
                .unitPrice(100.0)
                .order(order1)
                .build();

        line3 = OrderLine.builder()
                .idOrderLine(3L)
                .productId(103L)
                .quantity(3)
                .unitPrice(50.0)
                .order(order2) // Lien avec order2
                .build();
    }

    // ===========================
    // 4️⃣ Test de findAllByOrderIdOrder pour un order existant
    // ===========================
    @Test
    void testFindAllByOrderIdOrder() {
        // ---------------------------
        // 4a. On simule le comportement du repository
        // Quand on appelle findAllByOrderIdOrder avec order1.getIdOrder(),
        // il doit retourner line1 et line2
        // ---------------------------
        when(orderLineRepository.findAllByOrderIdOrder(order1.getIdOrder()))
                .thenReturn(Arrays.asList(line1, line2));

        // Quand on appelle findAllByOrderIdOrder avec order2.getIdOrder(),
        // il doit retourner line3
        when(orderLineRepository.findAllByOrderIdOrder(order2.getIdOrder()))
                .thenReturn(List.of(line3));

        // ---------------------------
        // 4b. On appelle la méthode à tester
        // ---------------------------
        List<OrderLine> order1Lines = orderLineRepository.findAllByOrderIdOrder(order1.getIdOrder());
        List<OrderLine> order2Lines = orderLineRepository.findAllByOrderIdOrder(order2.getIdOrder());

        // ---------------------------
        // 4c. Vérification des résultats
        // ---------------------------
        assertNotNull(order1Lines); // On vérifie que la liste n'est pas null
        assertEquals(2, order1Lines.size()); // Vérifie que order1 a bien 2 lignes
        assertTrue(order1Lines.containsAll(Arrays.asList(line1, line2))); // Vérifie que ce sont bien line1 et line2

        assertNotNull(order2Lines);
        assertEquals(1, order2Lines.size()); // Vérifie que order2 a bien 1 ligne
        assertTrue(order2Lines.contains(line3)); // Vérifie que c'est bien line3

        // ---------------------------
        // 4d. Vérification que le repository mocké a été appelé exactement 1 fois pour chaque order
        // ---------------------------
        verify(orderLineRepository, times(1)).findAllByOrderIdOrder(order1.getIdOrder());
        verify(orderLineRepository, times(1)).findAllByOrderIdOrder(order2.getIdOrder());
    }

    // ===========================
    // 5️⃣ Test de findAllByOrderIdOrder pour un order inexistant
    // ===========================
    @Test
    void testFindAllByOrderIdOrderEmpty() {
        // ---------------------------
        // 5a. On simule que l'orderId n'existe pas : retourne une liste vide
        // ---------------------------
        when(orderLineRepository.findAllByOrderIdOrder(999L)).thenReturn(List.of());

        // ---------------------------
        // 5b. Appel de la méthode
        // ---------------------------
        List<OrderLine> result = orderLineRepository.findAllByOrderIdOrder(999L);

        // ---------------------------
        // 5c. Vérifications
        // ---------------------------
        assertNotNull(result); // La liste n'est pas null
        assertTrue(result.isEmpty()); // La liste est bien vide

        // ---------------------------
        // 5d. Vérification que le repository mocké a été appelé 1 fois
        // ---------------------------
        verify(orderLineRepository, times(1)).findAllByOrderIdOrder(999L);
    }
}
