package tn.esprit.restaurant.repository.roomservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.roomservice.RoomServiceOrder;

@Repository
public interface RoomServiceOrderRepository extends JpaRepository<RoomServiceOrder, Long> {

    List<RoomServiceOrder> findByRestaurantId(Long restaurantId);

    List<RoomServiceOrder> findByClientId(Long clientId);

    List<RoomServiceOrder> findBySejourId(Long sejourId);
}