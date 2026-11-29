package tn.esprit.restaurant.service.plat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.util.List;
import tn.esprit.restaurant.dto.plat.PlatRequest;
import tn.esprit.restaurant.dto.plat.PlatResponse;
import tn.esprit.restaurant.entity.menu.Menu;
import tn.esprit.restaurant.entity.plat.Plat;
import tn.esprit.restaurant.entity.plat.PlatCategorie;
import tn.esprit.restaurant.mapper.plat.PlatMapper;
import tn.esprit.restaurant.repository.plat.PlatRepository;
import tn.esprit.restaurant.service.menu.MenuService;

@Service
@Transactional(readOnly = true)
public class PlatService {

    private final PlatRepository platRepository;
    private final MenuService menuService;

    public PlatService(PlatRepository platRepository, MenuService menuService) {
        this.platRepository = platRepository;
        this.menuService = menuService;
    }

    /** Liste les plats, avec filtres optionnels menuId et categorie */
    public List<PlatResponse> findAll(Long menuId, PlatCategorie categorie) {
        List<Plat> plats;
        if (menuId != null && categorie != null) {
            plats = platRepository.findByMenuIdAndCategorie(menuId, categorie);
        } else if (menuId != null) {
            plats = platRepository.findByMenuId(menuId);
        } else if (categorie != null) {
            plats = platRepository.findByCategorie(categorie);
        } else {
            plats = platRepository.findAll();
        }
        return plats.stream().map(PlatMapper::toResponse).toList();
    }

    /** Plats d'un menu (404 si le menu n'existe pas) */
    public List<PlatResponse> findByMenu(Long menuId) {
        menuService.getMenu(menuId);
        return findAll(menuId, null);
    }

    public PlatResponse findById(Long id) {
        return PlatMapper.toResponse(getPlat(id));
    }

    @Transactional
    public PlatResponse create(PlatRequest request) {
        Menu menu = menuService.getMenu(request.menuId());
        if (platRepository.existsByMenuIdAndNomIgnoreCase(menu.getId(), request.nom().trim())) {
            throw new ConflictException("Le menu " + menu.getId()
                    + " contient déjà un plat nommé \"" + request.nom().trim() + "\"");
        }
        Plat plat = PlatMapper.toEntity(request, menu);
        return PlatMapper.toResponse(platRepository.save(plat));
    }

    @Transactional
    public PlatResponse update(Long id, PlatRequest request) {
        Plat plat = getPlat(id);
        Menu menu = menuService.getMenu(request.menuId());
        if (platRepository.existsByMenuIdAndNomIgnoreCaseAndIdNot(menu.getId(), request.nom().trim(), id)) {
            throw new ConflictException("Le menu " + menu.getId()
                    + " contient déjà un autre plat nommé \"" + request.nom().trim() + "\"");
        }
        PlatMapper.updateEntity(plat, request, menu);
        return PlatMapper.toResponse(platRepository.save(plat));
    }

    @Transactional
    public void delete(Long id) {
        platRepository.delete(getPlat(id));
        platRepository.flush();
    }

    public Plat getPlat(Long id) {
        return platRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plat", id));
    }
}