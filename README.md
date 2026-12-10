Boutique en ligne – Architecture Microservices

Application de gestion d'une boutique en ligne développée avec Java, Spring Boot et Spring Cloud, selon une architecture microservices. Le projet permet de gérer les clients, les produits, les stocks, les commandes et les statistiques commerciales à travers plusieurs services indépendants communiquant via des API REST.

 1. Présentation du projet

Ce projet a pour objectif de mettre en pratique les concepts fondamentaux de l'architecture microservices, notamment la communication interservices, la découverte dynamique des services, le routage centralisé et la répartition de charge.

L'application est composée de plusieurs microservices indépendants, chacun ayant une responsabilité précise et, pour les services métier, sa propre base de données.

Fonctionnalités principales

- Gestion des clients : ajout, consultation, modification et suppression.
- Gestion des produits : gestion du catalogue, des prix et des stocks.
- Gestion des commandes : création et consultation des commandes.
- Vérification de la disponibilité des produits avant confirmation.
- Diminution automatique des stocks après une commande validée.
- Compensation des stocks en cas d'échec partiel du traitement.
- Tableau de bord présentant les statistiques commerciales.
- Découverte des services avec Eureka.
- Routage centralisé avec Spring Cloud Gateway.
- Répartition des requêtes entre plusieurs instances avec Spring Cloud LoadBalancer.

2. Architecture du projet

L'application repose sur une architecture composée de six services principaux :

|Service| Port| Responsabilité |
|---|---|---|
|Eureka Service| 8761| Découverte et enregistrement des services|
|Gateway Service| 8888| Point d'entrée unique et routage des requêtes|
|Customer Service| 8787| Gestion des clients|
|Product Service| 8686| Gestion des produits et des stocks|
|Order Service| 8585| Traitement et gestion des commandes|
|Dashboard Service| 8484| Agrégation et affichage des statistiques|

Le service "product-service" peut être lancé sur plusieurs ports, notamment 8686 et 8687, afin de tester la répartition de charge.

Communication entre les services

- Le client envoie ses requêtes à l'API Gateway.
- La Gateway redirige les requêtes vers le microservice concerné.
- "order-service" communique avec "customer-service" et "product-service" à l'aide d'OpenFeign.
- "dashboard-service" récupère les données nécessaires auprès des autres services via des requêtes HTTP GET.
- Eureka assure l'enregistrement et la découverte dynamique des services.

 3. Technologies utilisées

|Technologie| Version / Utilisation|
|---|---|---|
|Java| JDK 21|
|Spring Boot| 4.0.8|
|Spring Cloud| 2025.1.3|
|Spring Data JPA| Persistance des données|
|Hibernate| 7.2.24|
|MySQL| 8.0.46|
|Maven| Gestion des dépendances|
|Spring Cloud Gateway| Routage des requêtes|
|Netflix Eureka| Service Discovery|
|OpenFeign| Communication interservices|
|Spring Cloud LoadBalancer| Répartition de charge|
|ARC| Tests des API REST|
|IntelliJ IDEA| Environnement de développement|

4. Organisation des bases de données

Chaque microservice métier possède sa propre base de données MySQL :

|Base de données| Contenu|
|---|---|---|
|"customer_db"| Informations des clients|
|"product_db"| Produits, prix et stocks|
|"order_db"| Commandes et lignes de commande|

Les bases de données sont indépendantes. Le service des commandes conserve les identifiants des clients et des produits et récupère leurs informations à travers les API des services concernés.

 5. Installation et configuration

Prérequis

Avant de lancer le projet, installer :

- JDK 21.
- MySQL Server 8.
- Maven.
- IntelliJ IDEA ou un autre IDE compatible avec Java.

Étape 1 : Cloner le dépôt

git clone https://github.com/nesrinecherif01-rgb
/boutique-microservices.git

cd boutique-microservices

Remplacer "TON-USERNAME" par le nom du compte GitHub propriétaire du dépôt.

Étape 2 : Configurer MySQL

Vérifier les paramètres de connexion à MySQL dans les fichiers "application.properties" de chaque service.

Les bases de données utilisées sont :

customer_db
product_db
order_db

Le dossier "database/" contient le script d'initialisation SQL du projet.

Adapter les paramètres de connexion selon l'environnement local :

spring.datasource.url=jdbc:mysql://localhost:3306/customer_db
spring.datasource.username=root
spring.datasource.password=VOTRE_MOT_DE_PASSE

Chaque service doit utiliser sa propre base et ses paramètres de connexion correspondants.

Étape 3 : Lancer les microservices

Les services doivent être démarrés dans l'ordre suivant :

1. "eureka-service"
2. "customer-service"
3. "product-service"
4. "order-service"
5. "dashboard-service"
6. "gateway-service"

Après le démarrage, accéder à l'interface Eureka :

http://localhost:8761

Vérifier que les services apparaissent dans la liste des instances enregistrées.

 6. Traitement d'une commande

Le traitement d'une commande est orchestré par "order-service".

Le processus comprend les opérations suivantes :

1. Réception de la demande de commande.
2. Vérification de l'existence du client via OpenFeign.
3. Vérification de l'existence des produits.
4. Vérification des quantités disponibles.
5. Enregistrement initial de la commande.
6. Diminution des stocks des produits concernés.
7. Confirmation de la commande si toutes les opérations réussissent.

Gestion des échecs et compensation

En cas d'échec lors de la diminution des stocks, le service restaure les quantités déjà retirées et marque la commande comme annulée.

Ce mécanisme s'inspire du modèle Saga avec compensation, afin de gérer les échecs entre plusieurs services indépendants.


 7. Sécurité du Dashboard

L'accès à l'endpoint du tableau de bord est protégé par une clé d'administration transmise dans l'en-tête HTTP :

X-Admin-Key: admin123

Endpoint :

GET http://localhost:8888/dashboard/stats

Comportement attendu :

- Sans clé valide : "401 Unauthorized".
- Avec clé valide : "200 OK".

Remarque : la clé présentée ici est une valeur de démonstration. Elle doit être remplacée et externalisée dans un environnement réel.

8. Tests de l'application

Les API REST peuvent être testées avec ARC.

Toutes les requêtes destinées aux services métier passent par la Gateway :

http://localhost:8888

Exemples d'endpoints :

|Méthode| Endpoint| Description|
|---|---|---|
|GET| "/customers"| Liste des clients|
|GET| "/customers/1"| Détail d'un client|
|POST| "/customers"| Création d'un client|
|GET| "/products"| Liste des produits|
|GET| "/products/1"| Détail d'un produit|
|POST| "/products"| Création d'un produit|
|PUT| "/products/1"| Modification d'un produit|
|DELETE| "/products/1"| Suppression d'un produit|
|POST| "/orders"| Création d'une commande|
|GET| "/orders"| Liste des commandes|
|GET| "/orders/1"| Détail d'une commande|
|GET| "/dashboard/stats"| Statistiques commerciales|

Les tests permettent également de vérifier la compensation des stocks, l'authentification du dashboard et la répartition de charge entre plusieurs instances de "product-service".

9. Structure du dépôt

boutique-microservices/
│
├── customer-service/
├── product-service/
├── order-service/
├── dashboard-service/
├── gateway-service/
├── eureka-service/
│
├── database/
│   └── init.sql
│
├── .gitignore
└── README.md

Chaque dossier de service contient son propre projet Maven, ses dépendances, son code source et son fichier de configuration.

10. Perspectives d'amélioration

Plusieurs évolutions peuvent être envisagées :

- Mise en place d'une authentification centralisée avec JWT.
- Conteneurisation des services avec Docker.
- Orchestration avec Kubernetes.
- Mise en place d'une supervision avancée.
- Intégration d'un système de messagerie asynchrone avec RabbitMQ ou Kafka.
- Amélioration de la gestion des erreurs et de résilience. 
