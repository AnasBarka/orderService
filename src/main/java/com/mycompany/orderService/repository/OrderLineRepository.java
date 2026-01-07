package com.mycompany.orderService.repository;

import com.mycompany.orderService.entity.OrderLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/*
 =========================================================================
 EXAMEN - ORDERLINE REPOSITORY
 =========================================================================

 RÔLE :
 - Interface Spring Data JPA
 - Fournit l’accès CRUD de base pour OrderLine
 - Méthodes personnalisées basées sur le nom (query derivation)

 POINTS TECHNIQUES / VARIANTES :
 - findAllByOrderIdOrder(Long orderId) :
   • Méthode dérivée JPA qui récupère toutes les lignes d’une commande
   • Le nom doit respecter la convention JPA
 - Variantes possibles :
   • Ajouter des filtres (par produit, par date)
   • Utiliser @Query si le prof demande SQL custom
 =========================================================================
*/
@Repository
public interface OrderLineRepository extends JpaRepository<OrderLine, Long> {

    List<OrderLine> findAllByOrderIdOrder(Long orderId);
}
