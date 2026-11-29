package tn.esprit.restaurant.repository.soiree;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.soiree.SoireeTheme;

@Repository
public interface SoireeThemeRepository extends JpaRepository<SoireeTheme, Long> {

    List<SoireeTheme> findByRestaurantId(Long restaurantId);
}