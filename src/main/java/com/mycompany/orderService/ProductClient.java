package com.mycompany.orderService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/*
 =========================================================================
 EXAMEN - PRODUCT CLIENT
 =========================================================================

 RÔLE :
 - Composant dédié aux appels REST vers ProductService
 - Centralise toutes les interactions avec le microservice produit
 - Découple OrderService du détail technique de ProductService

 POINTS TECHNIQUES :
 - Utilisation de WebClient pour communication non bloquante
 - Ici, block() est utilisé pour garder un comportement SYNCHRONE
   → pratique si la logique métier OrderService n’est pas réactive
 - Injection de l’URL du ProductService via application.properties
 - Sépare le code REST du Service principal (OrderService)
 - Variantes examen :
     • Appel GET pour récupérer infos produit
     • Gestion d’erreur spécifique avec exceptions personnalisées
     • Timeout / retry / circuit breaker (exercice avancé)

 A L’EXAMEN :
 - ProductService ne contient jamais de logique métier de commande
 - Toute la logique "diminuer stock si commande validée" reste dans OrderService
 - ProductClient ne fait que *transmettre* la demande REST
 =========================================================================
*/
@Component
public class ProductClient {

    private final WebClient webClient;

    // Injection de l'URL de ProductService depuis application.properties
    public ProductClient(@Value("${product.service.url}") String productServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(productServiceUrl)
                .build();
    }

    /**
     * Appelle le ProductService pour diminuer le stock d'un produit.
     * - Si le stock est insuffisant, ProductService renvoie une erreur HTTP
     * - Une exception Runtime est levée côté OrderService
     * - block() rend l’appel synchrone (utile pour transactional)
     */
    public void decreaseStock(Long productId, int quantity) {
        try {
            webClient.post()
                    .uri("/{id}/decreaseStock?quantity={q}", productId, quantity)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block(); // bloquant pour garder le comportement synchrone
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Erreur lors de la diminution du stock pour le produit "
                    + productId + " (HTTP " + e.getRawStatusCode() + ")");
        }
    }
}
