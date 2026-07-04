package com.uti.svcmenu.service.impl;

import com.uti.svcmenu.dto.DishRequest;
import com.uti.svcmenu.dto.DishResponse;
import com.uti.svcmenu.exception.BusinessRuleException;
import com.uti.svcmenu.exception.DuplicateResourceException;
import com.uti.svcmenu.exception.ResourceNotFoundException;
import com.uti.svcmenu.mapper.DishMapper;
import com.uti.svcmenu.model.Dish;
import com.uti.svcmenu.repository.DishRepository;
import com.uti.svcmenu.service.DishService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DishServiceImpl implements DishService {
    private final DishRepository dishRepository;
    private final DishMapper dishMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DishResponse> getAllDishes() {

        log.info("Obteniendo todos los platos");

        return dishRepository.findAll()
                .stream()
                .map(dishMapper::toResponse)
                .collect(Collectors.toList());

    }

    @Override
    @Transactional(readOnly = true)
    public DishResponse getDishById(Long id) {

        log.info("Buscando plato con id {}", id);

        Dish dish = dishRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe un plato con id: " + id));

        return dishMapper.toResponse(dish);

    }

    @Override
    @Transactional
    public DishResponse createDish(DishRequest request) {

        log.info("Creando plato {}", request.getName());

        if (dishRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                    "Ya existe un plato con el nombre: " + request.getName());
        }

        validatePrice(request.getPrice());

        Dish dish = dishMapper.toEntity(request);

        Dish savedDish = dishRepository.save(dish);

        log.info("Plato creado correctamente con id {}", savedDish.getId());

        return dishMapper.toResponse(savedDish);

    }

    @Override
    @Transactional
    public DishResponse updateDish(Long id, DishRequest request) {

        log.info("Actualizando plato {}", id);

        Dish dish = dishRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe un plato con id: " + id));

        if (dishRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new DuplicateResourceException(
                    "Ya existe otro plato con el nombre: " + request.getName());
        }

        validatePrice(request.getPrice());

        dishMapper.updateEntityFromRequest(request, dish);

        Dish updatedDish = dishRepository.save(dish);

        log.info("Plato actualizado correctamente");

        return dishMapper.toResponse(updatedDish);

    }

    @Override
    @Transactional
    public void deleteDish(Long id) {

        log.info("Eliminando plato {}", id);

        if (!dishRepository.existsById(id)) {

            throw new ResourceNotFoundException(
                    "No existe un plato con id: " + id);

        }

        dishRepository.deleteById(id);

        log.info("Plato eliminado correctamente");

    }

    private void validatePrice(Double price) {

        if (price == null || price <= 0) {

            throw new BusinessRuleException(
                    "El precio del plato debe ser mayor a 0.");

        }

    }
}
