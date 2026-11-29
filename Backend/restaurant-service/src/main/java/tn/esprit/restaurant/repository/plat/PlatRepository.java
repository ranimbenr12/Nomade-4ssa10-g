package tn.esprit.restaurant.repository.plat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.plat.Plat;
import tn.esprit.restaurant.entity.plat.PlatCategorie;

@Repository
public interface PlatRepository extends JpaRepository<Plat, Long> {

    List<Plat> findByMenuId(Long menuId);

    List<Plat> findByCategorie(PlatCategorie categorie);

    List<Plat> findByMenuIdAndCategorie(Long menuId, PlatCategorie categorie);

    boolean existsByMenuIdAndNomIgnoreCase(Long menuId, String nom);

    boolean existsByMenuIdAndNomIgnoreCaseAndIdNot(Long menuId, String nom, Long id);
}