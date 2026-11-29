package tn.esprit.restaurant.repository.menu;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.menu.Menu;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {

    List<Menu> findByRestaurantId(Long restaurantId);

    boolean existsByRestaurantIdAndNomIgnoreCase(Long restaurantId, String nom);

    boolean existsByRestaurantIdAndNomIgnoreCaseAndIdNot(Long restaurantId, String nom, Long id);
}