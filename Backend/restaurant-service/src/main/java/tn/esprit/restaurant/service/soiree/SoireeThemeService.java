package tn.esprit.restaurant.service.soiree;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.BadRequestException;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import tn.esprit.restaurant.dto.soiree.SoireeThemeRequest;
import tn.esprit.restaurant.dto.soiree.SoireeThemeResponse;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.soiree.SoireeTheme;
import tn.esprit.restaurant.mapper.soiree.SoireeThemeMapper;
import tn.esprit.restaurant.repository.soiree.SoireeThemeRepository;
import tn.esprit.restaurant.service.restaurant.RestaurantService;

@Service
@Transactional(readOnly = true)
public class SoireeThemeService {

    private final SoireeThemeRepository soireeRepository;
    private final RestaurantService restaurantService;

    public SoireeThemeService(SoireeThemeRepository soireeRepository, RestaurantService restaurantService) {
        this.soireeRepository = soireeRepository;
        this.restaurantService = restaurantService;
    }

    /** Liste les soirées, avec filtre optionnel restaurantId */
    public List<SoireeThemeResponse> findAll(Long restaurantId) {
        List<SoireeTheme> soirees = restaurantId != null
                ? soireeRepository.findByRestaurantId(restaurantId)
                : soireeRepository.findAll();
        return soirees.stream().map(SoireeThemeMapper::toResponse).toList();
    }

    public SoireeThemeResponse findById(Long id) {
        return SoireeThemeMapper.toResponse(getSoiree(id));
    }

    @Transactional
    public SoireeThemeResponse create(SoireeThemeRequest request) {
        if (request.dateHeure().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("La date de la soirée doit être dans le futur");
        }
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        SoireeTheme soiree = new SoireeTheme();
        SoireeThemeMapper.updateEntity(soiree, request, restaurant);
        soiree.setPlacesRestantes(request.placesTotal()); // au départ, toutes les places sont libres
        return SoireeThemeMapper.toResponse(soireeRepository.save(soiree));
    }

    @Transactional
    public SoireeThemeResponse update(Long id, SoireeThemeRequest request) {
        SoireeTheme soiree = getSoiree(id);
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        // on garde le nombre de places déjà prises : restantes = restantes + (nouveau total - ancien total)
        int placesRestantes = soiree.getPlacesRestantes() + (request.placesTotal() - soiree.getPlacesTotal());
        if (placesRestantes < 0) {
            throw new ConflictException("Impossible de réduire à " + request.placesTotal()
                    + " places : " + (soiree.getPlacesTotal() - soiree.getPlacesRestantes()) + " sont déjà réservées");
        }
        SoireeThemeMapper.updateEntity(soiree, request, restaurant);
        soiree.setPlacesRestantes(placesRestantes);
        return SoireeThemeMapper.toResponse(soireeRepository.save(soiree));
    }

    @Transactional
    public void delete(Long id) {
        soireeRepository.delete(getSoiree(id));
        soireeRepository.flush(); // 409 tout de suite s'il reste des réservations liées
    }

    public SoireeTheme getSoiree(Long id) {
        return soireeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Soirée", id));
    }

    /** Retire des places (réservation). 409 s'il n'en reste pas assez. */
    @Transactional
    public void reserverPlaces(SoireeTheme soiree, int nbPlaces) {
        if (nbPlaces > soiree.getPlacesRestantes()) {
            throw new ConflictException("Il ne reste que " + soiree.getPlacesRestantes()
                    + " place(s) pour la soirée \"" + soiree.getTitre() + "\", " + nbPlaces + " demandée(s)");
        }
        soiree.setPlacesRestantes(soiree.getPlacesRestantes() - nbPlaces);
        soireeRepository.save(soiree);
    }

    /** Rend des places (annulation, suppression ou réduction d'une réservation). */
    @Transactional
    public void libererPlaces(SoireeTheme soiree, int nbPlaces) {
        soiree.setPlacesRestantes(Math.min(soiree.getPlacesTotal(), soiree.getPlacesRestantes() + nbPlaces));
        soireeRepository.save(soiree);
    }
}