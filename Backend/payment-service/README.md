# Payment Service (Nomade) — port 8087

## Avant de lancer
1. Créer la base PostgreSQL `payment_db` (pgAdmin → Databases → Create).
2. Mettre ton mot de passe PostgreSQL dans `application.properties` (`CHANGE_MOI`).
3. RabbitMQ démarré (`rabbitmq-service start`).

## Ordre de démarrage
RabbitMQ → Eureka → Booking → Payment

## Scénario
1. POST Booking `/api/reservations` → Booking publie « Nouvelle réservation : <id> | ... | montant X » dans `reservationQueue`.
2. Payment lit le message → crée un paiement EN_ATTENTE.
3. GET `http://localhost:8087/api/paiements` → copier l'id du paiement.
4. PATCH `http://localhost:8087/api/paiements/{id}/payer?methode=CARTE` → PAYE, Payment publie l'id de la réservation dans `paymentQueue`.
5. Booking lit le message → réservation CONFIRMEE.
6. Si la réservation est annulée dans Booking → paiement ANNULE (ou REMBOURSE s'il était payé).
