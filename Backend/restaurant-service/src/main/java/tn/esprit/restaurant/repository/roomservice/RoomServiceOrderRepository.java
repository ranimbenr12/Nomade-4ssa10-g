package tn.esprit.restaurant.repository.roomservice;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.roomservice.RoomServiceOrder;
import java.util.Collection;
import tn.esprit.restaurant.entity.roomservice.OrderStatus;

@Repository
public interface RoomServiceOrderRepository extends JpaRepository<RoomServiceOrder, Long> {

    List<RoomServiceOrder> findByRestaurantId(Long restaurantId);

    List<RoomServiceOrder> findByClientId(UUID clientId);

    List<RoomServiceOrder> findBySejourId(UUID sejourId);

    List<RoomServiceOrder> findBySejourIdAndStatutIn(UUID sejourId, Collection<OrderStatus> statuts);
}