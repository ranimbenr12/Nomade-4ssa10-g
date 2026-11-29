package tn.esprit.restaurant.service.table;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.util.List;
import tn.esprit.restaurant.dto.table.RestaurantTableRequest;
import tn.esprit.restaurant.dto.table.RestaurantTableResponse;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.table.RestaurantTable;
import tn.esprit.restaurant.mapper.table.RestaurantTableMapper;
import tn.esprit.restaurant.repository.table.RestaurantTableRepository;
import tn.esprit.restaurant.service.restaurant.RestaurantService;

@Service
@Transactional(readOnly = true)
public class RestaurantTableService {

    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;

    public RestaurantTableService(RestaurantTableRepository tableRepository, RestaurantService restaurantService) {
        this.tableRepository = tableRepository;
        this.restaurantService = restaurantService;
    }

    /** Liste les tables, avec filtre optionnel restaurantId */
    public List<RestaurantTableResponse> findAll(Long restaurantId) {
        List<RestaurantTable> tables = restaurantId != null
                ? tableRepository.findByRestaurantId(restaurantId)
                : tableRepository.findAll();
        return tables.stream().map(RestaurantTableMapper::toResponse).toList();
    }

    public RestaurantTableResponse findById(Long id) {
        return RestaurantTableMapper.toResponse(getTable(id));
    }

    @Transactional
    public RestaurantTableResponse create(RestaurantTableRequest request) {
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        if (tableRepository.existsByRestaurantIdAndNumero(restaurant.getId(), request.numero())) {
            throw new ConflictException("Le restaurant " + restaurant.getId()
                    + " a déjà une table numéro " + request.numero());
        }
        RestaurantTable table = RestaurantTableMapper.toEntity(request, restaurant);
        return RestaurantTableMapper.toResponse(tableRepository.save(table));
    }

    @Transactional
    public RestaurantTableResponse update(Long id, RestaurantTableRequest request) {
        RestaurantTable table = getTable(id);
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        if (tableRepository.existsByRestaurantIdAndNumeroAndIdNot(restaurant.getId(), request.numero(), id)) {
            throw new ConflictException("Le restaurant " + restaurant.getId()
                    + " a déjà une autre table numéro " + request.numero());
        }
        RestaurantTableMapper.updateEntity(table, request, restaurant);
        return RestaurantTableMapper.toResponse(tableRepository.save(table));
    }

    @Transactional
    public void delete(Long id) {
        tableRepository.delete(getTable(id));
        tableRepository.flush();
    }

    public RestaurantTable getTable(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
    }
}