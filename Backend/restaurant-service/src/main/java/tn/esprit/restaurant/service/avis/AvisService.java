package tn.esprit.restaurant.service.avis;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.BadRequestException;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import tn.esprit.restaurant.dto.avis.AvisRequest;
import tn.esprit.restaurant.dto.avis.AvisResponse;
import tn.esprit.restaurant.entity.avis.Avis;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.mapper.avis.AvisMapper;
import tn.esprit.restaurant.repository.avis.AvisRepository;
import tn.esprit.restaurant.service.restaurant.RestaurantService;

@Service
@Transactional(readOnly = true)
public class AvisService {

    private final AvisRepository avisRepository;
    private final RestaurantService restaurantService;

    public AvisService(AvisRepository avisRepository, RestaurantService restaurantService) {
        this.avisRepository = avisRepository;
        this.restaurantService = restaurantService;
    }

    /** Liste les avis, avec filtre optionnel restaurantId */
    public List<AvisResponse> findAll(Long restaurantId) {
        List<Avis> avis = restaurantId != null
                ? avisRepository.findByRestaurantId(restaurantId)
                : avisRepository.findAll();
        return avis.stream().map(AvisMapper::toResponse).toList();
    }

    /** Avis d'un restaurant (404 si le restaurant n'existe pas) */
    public List<AvisResponse> findByRestaurant(Long restaurantId) {
        restaurantService.getRestaurant(restaurantId);
        return findAll(restaurantId);
    }

    public AvisResponse findById(Long id) {
        return AvisMapper.toResponse(getAvis(id));
    }

    @Transactional
    public AvisResponse create(AvisRequest request) {
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        if (avisRepository.existsByRestaurantIdAndClientId(restaurant.getId(), request.clientId())) {
            throw new ConflictException("Le client " + request.clientId() + " a déjà donné son avis sur ce restaurant");
        }
        Avis avis = new Avis();
        avis.setRestaurant(restaurant);
        avis.setClientId(request.clientId());
        avis.setNote(request.note());
        avis.setCommentaire(request.commentaire());
        avis.setDate(LocalDateTime.now());
        return AvisMapper.toResponse(avisRepository.save(avis));
    }

    /** Seuls la note et le commentaire peuvent changer */
    @Transactional
    public AvisResponse update(Long id, AvisRequest request) {
        Avis avis = getAvis(id);
        if (!avis.getRestaurant().getId().equals(request.restaurantId()) || !avis.getClientId().equals(request.clientId())) {
            throw new BadRequestException("Le restaurant et le client d'un avis ne peuvent pas être modifiés");
        }
        avis.setNote(request.note());
        avis.setCommentaire(request.commentaire());
        return AvisMapper.toResponse(avisRepository.save(avis));
    }

    @Transactional
    public void delete(Long id) {
        avisRepository.delete(getAvis(id));
    }

    public Avis getAvis(Long id) {
        return avisRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avis", id));
    }
}