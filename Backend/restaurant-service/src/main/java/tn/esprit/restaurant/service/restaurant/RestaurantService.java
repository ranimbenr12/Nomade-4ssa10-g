package tn.esprit.restaurant.service.restaurant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.util.List;
import tn.esprit.restaurant.dto.restaurant.RestaurantRequest;
import tn.esprit.restaurant.dto.restaurant.RestaurantResponse;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.mapper.restaurant.RestaurantMapper;
import tn.esprit.restaurant.repository.restaurant.RestaurantRepository;

@Service
@Transactional(readOnly = true)
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    /** Liste les restaurants, avec filtres optionnels hotelId et typeCuisine */
    public List<RestaurantResponse> findAll(Long hotelId, String typeCuisine) {
        boolean filtreCuisine = typeCuisine != null && !typeCuisine.isBlank();
        List<Restaurant> restaurants;
        if (hotelId != null && filtreCuisine) {
            restaurants = restaurantRepository.findByHotelIdAndTypeCuisineIgnoreCase(hotelId, typeCuisine.trim());
        } else if (hotelId != null) {
            restaurants = restaurantRepository.findByHotelId(hotelId);
        } else if (filtreCuisine) {
            restaurants = restaurantRepository.findByTypeCuisineIgnoreCase(typeCuisine.trim());
        } else {
            restaurants = restaurantRepository.findAll();
        }
        return restaurants.stream().map(RestaurantMapper::toResponse).toList();
    }

    public RestaurantResponse findById(Long id) {
        return RestaurantMapper.toResponse(getRestaurant(id));
    }

    @Transactional
    public RestaurantResponse create(RestaurantRequest request) {
        if (restaurantRepository.existsByHotelIdAndNomIgnoreCase(request.hotelId(), request.nom().trim())) {
            throw new ConflictException("L'hôtel " + request.hotelId()
                    + " a déjà un restaurant nommé \"" + request.nom().trim() + "\"");
        }
        Restaurant restaurant = RestaurantMapper.toEntity(request);
        return RestaurantMapper.toResponse(restaurantRepository.save(restaurant));
    }

    @Transactional
    public RestaurantResponse update(Long id, RestaurantRequest request) {
        Restaurant restaurant = getRestaurant(id);
        if (restaurantRepository.existsByHotelIdAndNomIgnoreCaseAndIdNot(request.hotelId(), request.nom().trim(), id)) {
            throw new ConflictException("L'hôtel " + request.hotelId()
                    + " a déjà un autre restaurant nommé \"" + request.nom().trim() + "\"");
        }
        RestaurantMapper.updateEntity(restaurant, request);
        return RestaurantMapper.toResponse(restaurantRepository.save(restaurant));
    }

    @Transactional
    public void delete(Long id) {
        restaurantRepository.delete(getRestaurant(id));
        restaurantRepository.flush(); // déclenche tout de suite l'erreur 409 s'il reste des données liées
    }

    /** Récupère le restaurant ou lance une erreur 404 */
    public Restaurant getRestaurant(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
    }
}