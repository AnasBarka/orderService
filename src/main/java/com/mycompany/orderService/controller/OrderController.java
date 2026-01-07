package com.mycompany.orderService.controller;

import com.mycompany.orderService.dto.OrderDTO;
import com.mycompany.orderService.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 EXAMEN - ORDER CONTROLLER
 =========================

 POURQUOI UN CONTROLLER ?
 - Expose des endpoints REST (HTTP)
 - Reçoit et renvoie du JSON
 - Ne contient PAS de logique métier
 - Appelle uniquement la couche Service

 POURQUOI UTILISER UN DTO ?
 --------------------------
 DTO = Data Transfer Object

 - Le DTO est utilisé pour échanger des données entre :
     Client (Postman / Frontend) <-> Controller <-> Service
 - Il évite d’exposer directement les entités JPA
 - Il permet d’adapter la structure des données à l’API REST
 - Il est plus flexible si l’énoncé change à l’examen

 À L’EXAMEN :
 - Le prof attend souvent l’utilisation de DTO
 - Même si l’énoncé ne l’impose pas explicitement → BON POINT
*/
@RestController
@RequestMapping("/orders") // EXAMEN : endpoint racine (peut changer selon l’énoncé)
public class OrderController {

    /*
     EXAMEN :
     - Injection du OrderService
     - Le controller ne parle jamais directement au Repository
     - Toute la logique métier passe par le Service
    */
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /*
     EXAMEN - DTO (en sortie)
     -----------------------
     - Cette méthode retourne une liste de OrderDTO
     - Le client ne voit JAMAIS l'entité Order
     - Le DTO contient uniquement les données utiles à l’API
     - Si l’entité change, l’API REST peut rester identique
    */
    @GetMapping
    public List<OrderDTO> getAllOrders() {
        return orderService.getAllOrders();
    }

    /*
     EXAMEN - DTO (en sortie)
     -----------------------
     - Le Controller reçoit un ID
     - Le Service retourne un OrderDTO
     - Le Controller se contente de renvoyer la réponse HTTP

     GESTION D'ERREUR :
     - Si la commande n’existe pas → 404 NOT FOUND
     - Gestion simple suffisante pour l’examen
    */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable Long id) {
        try {
            OrderDTO order = orderService.getOrderById(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /*
     EXAMEN - DTO (en entrée)
     -----------------------
     - Le client envoie un JSON
     - Spring le convertit automatiquement en OrderDTO (@RequestBody)
     - Le Controller ne valide PAS la logique métier
     - Le DTO est transmis au Service

     POURQUOI PAS L’ENTITÉ ?
     ----------------------
     - Séparation des responsabilités
     - Sécurité (on ne reçoit pas directement l’entité JPA)
     - Plus simple à adapter si l’énoncé change
    */
    @PostMapping
    public OrderDTO createOrder(@RequestBody OrderDTO orderDTO) {
        // EXAMEN : le DTO est traité par le Service
        // (appel REST vers ProductService, calcul du total, sauvegarde)
        return orderService.addOrder(orderDTO);
    }

    /*
     EXAMEN :
     - Suppression d'une commande
     - Ne retourne rien (void)
     - Peut être facultatif à l’examen
     - Le DTO n’est pas nécessaire ici
    */
    @DeleteMapping("/{id}")
    public void deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
    }
}
