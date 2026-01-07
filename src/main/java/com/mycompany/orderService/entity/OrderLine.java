package com.mycompany.orderService.entity;

import jakarta.persistence.*;
import lombok.*;

/*
 =========================================================================
 EXAMEN - ORDERLINE ENTITY
 =========================================================================

 RÔLE :
 - Représente une ligne de commande (un produit + quantité + prix) dans la base
 - Chaque ligne appartient à une commande (relation Many-to-One)
 - Contient une référence au produit (productId) provenant du ProductService

 POINTS TECHNIQUES IMPORTANTS :
 - @ManyToOne(fetch = FetchType.LAZY) :
     • Charge l’ordre uniquement quand on y accède
     • Évite les jointures inutiles
 - @JoinColumn(name = "order_id") :
     • Définit le nom de la colonne FK
 - productId n’est PAS une relation JPA :
     • On stocke juste l’ID du produit distant (microservice)
     • Communication avec ProductService pour vérifier stock/prix
 - Variantes possibles en examen :
     • Eager fetch au lieu de Lazy
     • Relation bidirectionnelle obligatoire (Order a List<OrderLine>)
     • Changer le type productId en UUID ou String si le prof le demande
 =========================================================================
*/

@Entity
@Table(name = "order_lines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOrderLine;

    private Integer quantity;

    private Double unitPrice;

    // Many-to-One vers Order
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    // Référence au produit provenant du ProductService
    // PAS une relation JPA !
    @Column(nullable = false)
    private Long productId;
    /*
     * Category:
     * + id_category(PK) : long + name : string + description : string + addCategory(): void + updateCategory(): void [1.1]
     * |
     * appartient
     * |
     * [1.N]
     * Produit: + id_product(PK) : long + name : string + description : string + price : int + stock_quantity : int + id_category(FK) : long + addProduct() : void + updateProduct() : void + deleteProduct() : void + sortProduct() : void + getProductByCategory() : void + decreaseStockCommand() : void [1.1]
     * |
     * correspond
     * |
     * [1.N]
     * OrderLine: + id_orderLine(PK) : long + id_command(FK) : long + id_product(FK): long + quantity: int + unitPrice : int + createOrderLine(): void
     * [1,N]
     * |
     * associer/contient
     * |
     * [1.1] Order: + id_order(PK) : long + date : date + status : string + total_amount : int + addOrder(): void + updateOrder(): void + deleteOrder(): void + sortOrder(): void + getDetail(): void
     *
     * **/
}
