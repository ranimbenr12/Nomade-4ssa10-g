package tn.esprit.restaurant.repository.avis;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.avis.Avis;

@Repository
public interface AvisRepository extends JpaRepository<Avis, Long> {

    List<Avis> findByRestaurantId(Long restaurantId);

    boolean existsByRestaurantIdAndClientId(Long restaurantId, UUID clientId);
}