package com.mycompany.orderService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

/*
 =========================================================================
 EXAMEN - ORDER SERVICE APPLICATION
 =========================================================================

 RÔLE :
 - Classe principale qui lance l’application Spring Boot
 - Configuration centrale pour le microservice "OrderService"
 - Déclare les Beans globaux (ex : WebClient)

 POINTS TECHNIQUES :
 - @SpringBootApplication : combinaison de
     • @Configuration
     • @EnableAutoConfiguration
     • @ComponentScan
   → Spring scanne automatiquement tous les composants dans le package
 - main() : point d’entrée de l’application
 - Bean WebClient :
     • Permet de faire des appels REST vers d’autres microservices (ici ProductService)
     • Déclaré en @Bean pour injection automatique partout
     • Peut être utilisé dans les Services (ex : OrderService) pour vérifier stock
     • Variante examen : le prof pourrait demander un WebClient configuré avec timeout, logging ou filtre d’erreur

 IMPORTANT EXAMEN :
 - Aucune logique métier ici !
 - Les appels REST vers ProductService ne se font pas ici mais dans un Service dédié (ProductClient)
 - Cette classe ne doit jamais contenir de DAO, Entity ou logique métier
 =========================================================================
*/
@SpringBootApplication
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    /**
     * Bean WebClient pour appeler d'autres services REST (comme ProductService)
     * - WebClient.builder().build() → crée un client générique réutilisable
     * - Injection automatique via Spring (@Autowired ou constructor injection)
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder().build();
    }
}
