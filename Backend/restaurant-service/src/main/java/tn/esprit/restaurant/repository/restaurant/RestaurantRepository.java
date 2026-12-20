package tn.esprit.restaurant.repository.restaurant;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.restaurant.Restaurant;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByHotelId(UUID hotelId);

    List<Restaurant> findByTypeCuisineIgnoreCase(String typeCuisine);

    List<Restaurant> findByHotelIdAndTypeCuisineIgnoreCase(UUID hotelId, String typeCuisine);

    boolean existsByHotelIdAndNomIgnoreCase(UUID hotelId, String nom);

    boolean existsByHotelIdAndNomIgnoreCaseAndIdNot(UUID hotelId, String nom, Long id);
}