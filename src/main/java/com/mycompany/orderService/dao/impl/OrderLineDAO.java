package com.mycompany.orderService.dao.impl;

import com.mycompany.orderService.dao.IOrderLineDAO;
import com.mycompany.orderService.entity.OrderLine;
import com.mycompany.orderService.repository.OrderLineRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/*
 =========================================================================
 EXAMEN - ORDERLINE DAO
 =========================================================================

 RÔLE :
 - Encapsule l’accès aux données de la table order_lines
 - Ne contient PAS de logique métier
 - Utilisé par le Service pour persister et récupérer les lignes de commande

 POINTS TECHNIQUES / VARIANTES :
 - DAO sépare le Repository et la couche Service
   • Pratique à l’examen pour montrer architecture propre
 - Méthodes personnalisées possibles :
   • findAllByOrderId(Long id)
   • deleteByOrderId(Long id)
   • findAllByProductId(Long productId)
 - Pourquoi Optional dans findById ?
   • Permet de gérer l’absence de résultat et lancer exception métier
 =========================================================================
*/
@Repository
public class OrderLineDAO implements IOrderLineDAO {

    private final OrderLineRepository orderLineRepository;

    public OrderLineDAO(OrderLineRepository orderLineRepository) {
        this.orderLineRepository = orderLineRepository;
    }

    @Override
    public OrderLine save(OrderLine orderLine) {
        return orderLineRepository.save(orderLine);
    }

    @Override
    public Optional<OrderLine> findById(Long id) {
        return orderLineRepository.findById(id);
    }

    @Override
    public List<OrderLine> findAll() {
        return orderLineRepository.findAll();
    }

    @Override
    public List<OrderLine> findAllByOrderId(Long orderId) {
        return orderLineRepository.findAllByOrderIdOrder(orderId);
    }

    @Override
    public void deleteById(Long id) {
        orderLineRepository.deleteById(id);
    }
}
