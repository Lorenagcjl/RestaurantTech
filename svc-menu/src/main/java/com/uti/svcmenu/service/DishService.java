package com.uti.svcmenu.service;

import com.uti.svcmenu.dto.DishRequest;
import com.uti.svcmenu.dto.DishResponse;

import java.util.List;

public interface DishService {
    List<DishResponse> getAllDishes();

    DishResponse getDishById(Long id);

    DishResponse createDish(DishRequest request);

    DishResponse updateDish(Long id, DishRequest request);

    void deleteDish(Long id);
}
