package com.mycompany.orderService.service;

import com.mycompany.orderService.ProductClient;
import com.mycompany.orderService.dao.impl.OrderDAO;
import com.mycompany.orderService.dao.impl.OrderLineDAO;
import com.mycompany.orderService.dto.OrderDTO;
import com.mycompany.orderService.dto.OrderLineDTO;
import com.mycompany.orderService.entity.Order;
import com.mycompany.orderService.entity.OrderLine;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderDAO orderDAO;
    private final OrderLineDAO orderLineDAO;
    private final ProductClient productClient;

    public OrderService(OrderDAO orderDAO, OrderLineDAO orderLineDAO, ProductClient productClient) {
        this.orderDAO = orderDAO;
        this.orderLineDAO = orderLineDAO;
        this.productClient = productClient;
    }

    // ======================================================
    // AJOUTER UNE COMMANDE
    // ======================================================
    @Transactional
    public OrderDTO addOrder(OrderDTO dto) {

        // On crée une nouvelle commande à partir du DTO reçu depuis le front ou l'API.
        // On ne sauvegarde pas encore les lignes de commande, juste la commande principale.
        Order order = Order.builder()
                .date(dto.getDate())                // Date de la commande
                .status(dto.getStatus())            // Statut (ex: "EN_COURS", "VALIDEE")
                .totalAmount(dto.getTotal_amount()) // Montant total de la commande
                .build();

        // ===============================
        // 2️⃣ Sauvegarde temporaire de la commande
        // ===============================
        // On sauvegarde la commande seule pour générer son ID automatiquement
        // (clé primaire générée par la base de données).
        Order savedOrder = orderDAO.save(order);

        // ===============================
        // 3️⃣ Traitement des lignes de commande
        // ===============================
        // Pour chaque produit commandé (chaque ligne de commande) :
        // - on vérifie que le stock est suffisant dans ProductService
        // - si oui, on diminue le stock
        // - on sauvegarde la ligne de commande associée à cette commande
        List<OrderLine> lines = dto.getOrderLines().stream().map(l -> {

            // 🔹 Vérifier et diminuer le stock dans ProductService
            // Ici, on appelle ProductService via WebClient.
            // Si le stock est insuffisant, ProductService va lever une exception
            // et la transaction sera annulée (commande non créée).
            productClient.decreaseStock(l.getProductId(), l.getQuantity());

            // 🔹 Créer et sauvegarder la ligne de commande
            // On associe cette ligne à la commande principale (savedOrder)
            // et on définit les infos : produit, quantité, prix unitaire.
            return orderLineDAO.save(
                    OrderLine.builder()
                            .productId(l.getProductId())     // ID du produit
                            .quantity(l.getQuantity())       // Quantité commandée
                            .unitPrice(l.getUnitPrice())     // Prix unitaire du produit
                            .order(savedOrder)               // Lien vers la commande
                            .build()
            );
        }).collect(Collectors.toList()); // On collecte toutes les lignes dans une liste

        // ===============================
        // 4️⃣ Associer les lignes à la commande
        // ===============================
        // On met à jour la commande pour inclure toutes ses lignes.
        savedOrder.setOrderLines(lines);

        // ===============================
        // 5️⃣ Mapper l'entité vers un DTO
        // ===============================
        // Pour renvoyer un objet propre à l'API ou au front-end,
        // on convertit l'entité Order en OrderDTO avec toutes ses lignes.
        return mapToDTO(savedOrder);
    }

    public OrderDTO getOrderById(Long id) {
        return orderDAO.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public List<OrderDTO> getAllOrders() {
        return orderDAO.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.getOrderLines().forEach(l -> orderLineDAO.deleteById(l.getIdOrderLine()));
        orderDAO.deleteById(id);
    }

    // ======================================================
    // MAPPER
    // ======================================================
    private OrderDTO mapToDTO(Order order) {

        List<OrderLineDTO> lines = order.getOrderLines() == null ? List.of() :
                order.getOrderLines().stream().map(l ->
                        OrderLineDTO.builder()

                                .idOrderLine(l.getIdOrderLine())
                        .productId(l.getProductId())
                        .quantity(l.getQuantity())
                        .unitPrice(l.getUnitPrice())
                        .build()
        ).collect(Collectors.toList());

        return OrderDTO.builder()
                .id_order(order.getIdOrder())
                .date(order.getDate())
                .status(order.getStatus())
                .total_amount(order.getTotalAmount())
                .orderLines(lines)
                .build();
    }
}
