package tn.esprit.restaurant.service.menu;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.util.List;
import tn.esprit.restaurant.dto.menu.MenuRequest;
import tn.esprit.restaurant.dto.menu.MenuResponse;
import tn.esprit.restaurant.entity.menu.Menu;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.mapper.menu.MenuMapper;
import tn.esprit.restaurant.repository.menu.MenuRepository;
import tn.esprit.restaurant.service.restaurant.RestaurantService;

@Service
@Transactional(readOnly = true)
public class MenuService {

    private final MenuRepository menuRepository;
    private final RestaurantService restaurantService;

    public MenuService(MenuRepository menuRepository, RestaurantService restaurantService) {
        this.menuRepository = menuRepository;
        this.restaurantService = restaurantService;
    }

    /** Liste les menus, avec filtre optionnel restaurantId */
    public List<MenuResponse> findAll(Long restaurantId) {
        List<Menu> menus = restaurantId != null
                ? menuRepository.findByRestaurantId(restaurantId)
                : menuRepository.findAll();
        return menus.stream().map(MenuMapper::toResponse).toList();
    }

    /** Menus d'un restaurant (404 si le restaurant n'existe pas) */
    public List<MenuResponse> findByRestaurant(Long restaurantId) {
        restaurantService.getRestaurant(restaurantId);
        return findAll(restaurantId);
    }

    public MenuResponse findById(Long id) {
        return MenuMapper.toResponse(getMenu(id));
    }

    @Transactional
    public MenuResponse create(MenuRequest request) {
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        if (menuRepository.existsByRestaurantIdAndNomIgnoreCase(restaurant.getId(), request.nom().trim())) {
            throw new ConflictException("Le restaurant " + restaurant.getId()
                    + " a déjà un menu nommé \"" + request.nom().trim() + "\"");
        }
        Menu menu = MenuMapper.toEntity(request, restaurant);
        return MenuMapper.toResponse(menuRepository.save(menu));
    }

    @Transactional
    public MenuResponse update(Long id, MenuRequest request) {
        Menu menu = getMenu(id);
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        if (menuRepository.existsByRestaurantIdAndNomIgnoreCaseAndIdNot(restaurant.getId(), request.nom().trim(), id)) {
            throw new ConflictException("Le restaurant " + restaurant.getId()
                    + " a déjà un autre menu nommé \"" + request.nom().trim() + "\"");
        }
        MenuMapper.updateEntity(menu, request, restaurant);
        return MenuMapper.toResponse(menuRepository.save(menu));
    }

    @Transactional
    public void delete(Long id) {
        menuRepository.delete(getMenu(id));
        menuRepository.flush();
    }

    public Menu getMenu(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu", id));
    }
}