package tn.esprit.restaurant.repository.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.restaurant.Restaurant;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByHotelId(Long hotelId);

    List<Restaurant> findByTypeCuisineIgnoreCase(String typeCuisine);

    List<Restaurant> findByHotelIdAndTypeCuisineIgnoreCase(Long hotelId, String typeCuisine);

    boolean existsByHotelIdAndNomIgnoreCase(Long hotelId, String nom);

    boolean existsByHotelIdAndNomIgnoreCaseAndIdNot(Long hotelId, String nom, Long id);
}