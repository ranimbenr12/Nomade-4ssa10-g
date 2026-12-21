package tn.esprit.restaurant.service.roomservice;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.BadRequestException;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import tn.esprit.restaurant.dto.roomservice.OrderLineRequest;
import tn.esprit.restaurant.dto.roomservice.OrderStatusRequest;
import tn.esprit.restaurant.dto.roomservice.RoomServiceOrderRequest;
import tn.esprit.restaurant.dto.roomservice.RoomServiceOrderResponse;
import tn.esprit.restaurant.entity.plat.Plat;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.restaurant.RestaurantStatus;
import tn.esprit.restaurant.entity.roomservice.OrderLine;
import tn.esprit.restaurant.entity.roomservice.OrderStatus;
import tn.esprit.restaurant.entity.roomservice.RoomServiceOrder;
import tn.esprit.restaurant.mapper.roomservice.RoomServiceOrderMapper;
import tn.esprit.restaurant.repository.roomservice.RoomServiceOrderRepository;
import tn.esprit.restaurant.service.plat.PlatService;
import tn.esprit.restaurant.service.restaurant.RestaurantService;
import tn.esprit.restaurant.messaging.RestaurantEventPublisher;


@Service
@Transactional(readOnly = true)
public class RoomServiceOrderService {

    private final RoomServiceOrderRepository orderRepository;
    private final RestaurantService restaurantService;
    private final PlatService platService;
    private final RestaurantEventPublisher eventPublisher;

    public RoomServiceOrderService(RoomServiceOrderRepository orderRepository,
                                   RestaurantService restaurantService,
                                   PlatService platService,
                                   RestaurantEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.restaurantService = restaurantService;
        this.platService = platService;
        this.eventPublisher = eventPublisher;
    }

    /** Liste les commandes, avec filtres optionnels restaurantId, clientId et sejourId (un seul à la fois) */
    public List<RoomServiceOrderResponse> findAll(Long restaurantId, UUID clientId, UUID sejourId) {
        List<RoomServiceOrder> orders;
        if (restaurantId != null) {
            orders = orderRepository.findByRestaurantId(restaurantId);
        } else if (clientId != null) {
            orders = orderRepository.findByClientId(clientId);
        } else if (sejourId != null) {
            orders = orderRepository.findBySejourId(sejourId);
        } else {
            orders = orderRepository.findAll();
        }
        return orders.stream().map(RoomServiceOrderMapper::toResponse).toList();
    }

    public RoomServiceOrderResponse findById(Long id) {
        return RoomServiceOrderMapper.toResponse(getOrder(id));
    }

    @Transactional
    public RoomServiceOrderResponse create(RoomServiceOrderRequest request) {
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        if (restaurant.getStatut() != RestaurantStatus.ACTIF) {
            throw new ConflictException("Le restaurant \"" + restaurant.getNom() + "\" est fermé");
        }
        if (!restaurant.isLivraisonChambreActive()) {
            throw new ConflictException("Le restaurant \"" + restaurant.getNom() + "\" ne propose pas la livraison en chambre");
        }
        RoomServiceOrder order = new RoomServiceOrder();
        order.setRestaurant(restaurant);
        order.setClientId(request.clientId());
        order.setSejourId(request.sejourId());
        order.setNumeroChambre(request.numeroChambre().trim());
        order.setDateCommande(LocalDateTime.now());
        order.setStatut(OrderStatus.EN_ATTENTE);
        remplirLignes(order, request.lignes());
        RoomServiceOrder saved = orderRepository.save(order);
        eventPublisher.publierRoomServiceOrdered(saved); // envoyé après le commit
        return RoomServiceOrderMapper.toResponse(saved);
    }

    /** Modification possible seulement tant que la commande est EN_ATTENTE */
    @Transactional
    public RoomServiceOrderResponse update(Long id, RoomServiceOrderRequest request) {
        RoomServiceOrder order = getOrder(id);
        if (order.getStatut() != OrderStatus.EN_ATTENTE) {
            throw new ConflictException("Seule une commande EN_ATTENTE peut être modifiée");
        }
        if (!order.getRestaurant().getId().equals(request.restaurantId())) {
            throw new BadRequestException("Le restaurant d'une commande ne peut pas être modifié");
        }
        order.setClientId(request.clientId());
        order.setSejourId(request.sejourId());
        order.setNumeroChambre(request.numeroChambre().trim());
        remplirLignes(order, request.lignes());
        return RoomServiceOrderMapper.toResponse(orderRepository.save(order));
    }

    /** PATCH /{id}/status : EN_ATTENTE → EN_PREPARATION → LIVREE (ou ANNULEE avant la livraison) */
    @Transactional
    public RoomServiceOrderResponse updateStatus(Long id, OrderStatusRequest request) {
        RoomServiceOrder order = getOrder(id);
        if (!transitionValide(order.getStatut(), request.statut())) {
            throw new ConflictException("Passage impossible de " + order.getStatut() + " à " + request.statut());
        }
        order.setStatut(request.statut());
        return RoomServiceOrderMapper.toResponse(orderRepository.save(order));
    }

    /** Suppression refusée si la commande est en préparation ou livrée */
    @Transactional
    public void delete(Long id) {
        RoomServiceOrder order = getOrder(id);
        if (order.getStatut() == OrderStatus.EN_PREPARATION || order.getStatut() == OrderStatus.LIVREE) {
            throw new ConflictException("Une commande " + order.getStatut() + " ne peut pas être supprimée");
        }
        orderRepository.delete(order);
    }

    /** Réaction à ReservationCancelled (Booking) : annule les commandes pas encore livrées du séjour. Idempotent. */
    @Transactional
    public int annulerParSejour(UUID sejourId) {
        List<RoomServiceOrder> aAnnuler = orderRepository.findBySejourIdAndStatutIn(
                sejourId, List.of(OrderStatus.EN_ATTENTE, OrderStatus.EN_PREPARATION));
        aAnnuler.forEach(o -> o.setStatut(OrderStatus.ANNULEE));
        return aAnnuler.size();
    }

    public RoomServiceOrder getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande", id));
    }

    /** Remplace les lignes de la commande et recalcule le total avec les prix actuels des plats */
    private void remplirLignes(RoomServiceOrder order, List<OrderLineRequest> lignes) {
        order.getLignes().clear();
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLineRequest ligne : lignes) {
            Plat plat = platService.getPlat(ligne.platId());
            if (!plat.getMenu().getRestaurant().getId().equals(order.getRestaurant().getId())) {
                throw new BadRequestException("Le plat \"" + plat.getNom() + "\" n'appartient pas à ce restaurant");
            }
            if (!plat.isDisponible()) {
                throw new ConflictException("Le plat \"" + plat.getNom() + "\" n'est pas disponible");
            }
            OrderLine orderLine = new OrderLine();
            orderLine.setCommande(order);
            orderLine.setPlat(plat);
            orderLine.setQuantite(ligne.quantite());
            orderLine.setPrixUnitaire(plat.getPrix());
            order.getLignes().add(orderLine);
            total = total.add(plat.getPrix().multiply(BigDecimal.valueOf(ligne.quantite())));
        }
        order.setTotal(total.setScale(2, RoundingMode.HALF_UP));
    }

    private static boolean transitionValide(OrderStatus de, OrderStatus vers) {
        return switch (de) {
            case EN_ATTENTE -> vers == OrderStatus.EN_PREPARATION || vers == OrderStatus.ANNULEE;
            case EN_PREPARATION -> vers == OrderStatus.LIVREE || vers == OrderStatus.ANNULEE;
            case LIVREE, ANNULEE -> false;
        };
    }
}