# Nomade — Backend : Eureka + API Gateway + Transport Service

Chapitres 4 (Discovery Server) et 5 (API Gateway) du module AWD, appliqués au **Transport Service** (Rayen Zouabi, Membre 3).

| Projet | Port | Rôle |
|---|---|---|
| `eureka-server` | 8761 | Serveur de découverte (registre des instances) |
| `api-gateway` | 8085 | Point d'entrée unique : routage, load balancing, Swagger unifié, circuit breaker |
| `transport-service` | 8084 (+ 8094 pour une 2ᵉ instance) | Location de voitures et navettes aéroport ↔ hôtel, MySQL `service_transport_db` |

Prérequis : JDK 17+, Maven, MySQL démarré (XAMPP/WAMP) avec l'utilisateur `root` sans mot de passe. Pour d'autres identifiants, modifie `transport-service/src/main/resources/application.properties`. La base `service_transport_db` est créée automatiquement.

## Lancement (dans cet ordre)

```bash
cd eureka-server      && mvn spring-boot:run   # http://localhost:8761
cd transport-service  && mvn spring-boot:run   # instance 1 -> 8084
cd transport-service  && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8094   # instance 2 (load balancing)
cd api-gateway        && mvn spring-boot:run   # http://localhost:8085
```

Dans IntelliJ, tu peux aussi ouvrir chaque dossier comme un projet Maven et lancer la classe `*Application`. Pour la 2ᵉ instance, ajoute `--server.port=8094` dans *Program arguments*.

## Chapitre 4 — Discovery Server

- Dashboard Eureka : http://localhost:8761 → on voit `TRANSPORT-SERVICE` (2 instances : `transport-service:8084` et `:8094`) et `API-GATEWAY`.
- **Enregistrement** : au démarrage, le service envoie un `POST /eureka/apps/TRANSPORT-SERVICE`.
- **Heartbeat** : il envoie ensuite un `PUT` toutes les 30 s (`lease-renewal-interval-in-seconds`).
- **Éviction** : sans heartbeat pendant 90 s (`lease-expiration-duration-in-seconds`), l'instance est retirée. En local, le *self-preservation* peut retarder ce retrait.
- **Découverte côté client** : la Gateway récupère le registre (`fetch-registry`) et choisit elle-même l'instance.
- **Actuator** : `/actuator/health`, `/actuator/info` et `/actuator/metrics` sur chaque service. Le lien *status* du dashboard Eureka pointe vers `/actuator/info`.

## Chapitre 5 — API Gateway (workshop)

### Partie 1 — Projet Gateway
Le `pom.xml` contient `spring-cloud-starter-gateway` et `spring-cloud-starter-netflix-eureka-client`.

### Partie 2 — Configuration statique
- **Méthode 1 (classe Java)** : `config/StaticRoutesConfig.java`. Lancer avec `-Dspring-boot.run.profiles=java-routes`.
- **Méthode 2 (fichier de config)** : `application-static.yml`. Lancer avec `-Dspring-boot.run.profiles=static`.
- Les deux méthodes pointent vers `http://localhost:8084` avec les mêmes paths (point de vigilance du workshop).

### Partie 3 — Configuration dynamique avec Eureka (profil par défaut)
- `application.yml` : `uri: lb://transport-service`, avec les predicates `/vehicules/**`, `/locations/**`, `/navettes/**` et `/reservations-navette/**`.
- **2.a** : les logs `DEBUG` de `org.springframework.cloud.gateway`, `loadbalancer` et `reactor.netty.http.client` sont activés. De plus, chaque réponse du Transport Service porte l'en-tête `X-Instance-Port`, et l'instance logue `[transport-service:8084] GET /vehicules`.
- **2.b — Réponse attendue** : par défaut, Spring Cloud LoadBalancer applique le **Round Robin**. En commentant `@LoadBalancerClient` dans `LoadBalancerConfig.java`, les requêtes alternent 8084 → 8094 → 8084…
- **3 — Random uniquement sur Transport** : `config/LoadBalancerConfig.java` (`@LoadBalancerClient(name = "transport-service")`) et `config/TransportLoadBalancerConfig.java` (squelette du workshop complété avec `RandomLoadBalancer`). Les instances sont alors choisies sans ordre fixe. Prends les logs en capture d'écran pour le rendu.
- **Statique ou dynamique ?** Le dynamique (`lb://`) n'a pas besoin de connaître l'adresse du service et permet le load balancing, mais il dépend d'Eureka. Le statique est simple, mais il casse si le port ou l'IP change.

### Partie 4 — Documentation et tests
- Swagger du service seul : http://localhost:8084/swagger-ui.html
- **Portail unifié (à prendre en capture d'écran)** : http://localhost:8085/swagger-ui.html. La route `TRANSPORT-DOCS` réécrit `/transport/v3/api-docs` en `/v3/api-docs` sur le service.
- **Postman** : importe `postman/Atelier-API-Gateway-Transport.postman_collection.json`. Les 10 requêtes passent toutes par la Gateway (8085) et couvrent les codes 201, 200, 409 et 404. Lance-les dans l'ordre, puis exporte la collection.

### Bonus — Circuit Breaker
- Le filtre `CircuitBreaker` (`transportCB`) est placé sur la route `TRANSPORT`, avec un repli vers `/fallback/transport` (503 + `"degraded": true`).
- Pour le tester : arrête les instances du Transport Service, relance plusieurs requêtes, puis regarde l'état sur http://localhost:8085/actuator/circuitbreakers (`OPEN`).

## Communication entre microservices

### Synchrone — OpenFeign (Transport → Booking)

- Client : `client/BookingClient.java` utilise `@FeignClient(name = "booking-service")`. L'adresse de Booking est trouvée dans Eureka, sans URL ni port en dur.
- Endpoint appelé : `GET /api/reservations/{id}/stay-info` de Booking, qui renvoie l'hôtel (nom, adresse, ville) et les dates du séjour.
- Utilisé par :
  - `GET /locations/suggestions?reservationHotelId=<uuid>` : renvoie le séjour lu dans Booking et les véhicules libres dans la ville de l'hôtel pendant le séjour ;
  - `POST /locations` avec un `reservationHotelId` : Booking est appelé, et la location doit tomber pendant le séjour (sinon 400).
- Gestion des erreurs (`client/BookingGateway.java`) :
  - Booking répond 404 → **404** « Réservation d'hôtel introuvable » ;
  - Booking est arrêté ou absent d'Eureka → **503** « Booking Service indisponible ».
- Les appels Feign sont affichés dans la console (`logger-level=basic`), avec un timeout de 2 s pour la connexion et de 3 s pour la lecture.

### Asynchrone — RabbitMQ (Transport → transportQueue)

- On utilise le même broker et le même principe que Booking et Payment : une queue durable et des messages texte.
- Quand une location ou une réservation de navette est **confirmée**, Transport publie dans `transportQueue` (`messaging/TransportProducer.java`) :
  `Transport réservé : location 12 | client 1 | véhicule Kia Picanto | du 2027-07-01 au 2027-07-05 | réservation hôtel <uuid> | montant 360`
- Quand elle est **annulée**, il publie : `Transport annulé : location 12`.
- Le message part **après le commit** en base. Si RabbitMQ est arrêté, la confirmation réussit quand même et le message est seulement logué.
- Transport **n'écoute pas** `reservationQueue`. Cette queue est déjà lue par Payment, et deux consommateurs sur la même queue se partageraient les messages.
- Pour voir les messages : http://localhost:15672 (guest / guest) → **Queues** → `transportQueue` → **Get messages**.

## Docker

Chaque service a un `Dockerfile` (image `eclipse-temurin:17-jre` qui copie `target/*.jar`), comme celui de Booking.

```bash
# dans Backend/eureka-server, Backend/api-gateway et Backend/transport-service :
mvn clean package -DskipTests                         # construit le .jar de chaque module
# puis dans Backend/transport-service :
docker compose up -d --build                          # MySQL, RabbitMQ, Eureka, Transport, Gateway + Booking de l'équipe
docker compose down                                   # tout arrêter
```

| Conteneur | Port sur le PC |
|---|---|
| transport-mysql | 3307 (le 3306 reste au MySQL de XAMPP) |
| transport-rabbitmq | 5672 et 15672 (interface web) |
| eureka-server | 8761 |
| transport-service | 8084 |
| api-gateway | 8085 |
| booking-service / booking-postgres (option) | 8090 / 5433 |

**Avant `docker compose up`**, arrête les services lancés dans IntelliJ et le RabbitMQ du compose de Booking s'il tourne : ils utilisent les mêmes ports.

Dans Docker, chaque service s'annonce à Eureka par son nom de conteneur (`EUREKA_INSTANCE_HOSTNAME`), et non par `127.0.0.1`.

## Contrat d'API (via la Gateway, http://localhost:8085)

| Méthode | Endpoint | Action | Codes |
|---|---|---|---|
| POST | `/vehicules` | Ajouter un véhicule | 201, 400, 409 |
| GET | `/vehicules?ville=&debut=&fin=` | Véhicules disponibles | 200, 400 |
| GET | `/locations/suggestions?reservationHotelId=` | Séjour (Booking, OpenFeign) + véhicules libres | 200, 404, 503 |
| POST | `/locations` | Louer une voiture (Booking appelé si `reservationHotelId`) | 201, 400, 404, 409, 503 |
| PATCH | `/locations/{id}/statut` | Confirmer / annuler (`{"statut":"CONFIRMEE"}`) → message RabbitMQ | 200, 400, 404 |
| POST | `/navettes` | Ajouter une navette *(ajouté pour les tests)* | 201, 400 |
| GET | `/navettes?aeroport=&direction=[&dateHeure=]` | Chercher une navette | 200, 400 |
| POST | `/navettes/{id}/reservations` | Réserver une navette | 201, 400, 404, 409 |
| PATCH | `/reservations-navette/{id}/statut` | Confirmer / annuler | 200, 400, 404 |

**Pas encore implémenté** (hors chapitres 4 et 5) :
- le 401 (sécurité / JWT) ;
- l'écoute de « Réservation confirmée » publiée par Booking : il faudrait un exchange partagé par toute l'équipe (voir la partie asynchrone).
