package com.uti.svcmenu.controller;

import com.uti.svcmenu.dto.DishRequest;
import com.uti.svcmenu.dto.DishResponse;
import com.uti.svcmenu.service.DishService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu/dishes")
@RequiredArgsConstructor
@Slf4j
public class DishController {
    private final DishService dishService;

    @GetMapping
    public ResponseEntity<List<DishResponse>> getAllDishes() {

        log.info("GET /api/menu/dishes");

        return ResponseEntity.ok(dishService.getAllDishes());

    }

    @GetMapping("/{id}")
    public ResponseEntity<DishResponse> getDishById(@PathVariable Long id) {

        log.info("GET /api/menu/dishes/{}", id);

        return ResponseEntity.ok(dishService.getDishById(id));

    }

    @PostMapping
    public ResponseEntity<DishResponse> createDish(
            @Valid @RequestBody DishRequest request) {

        log.info("POST /api/menu/dishes");

        DishResponse response = dishService.createDish(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @PutMapping("/{id}")
    public ResponseEntity<DishResponse> updateDish(
            @PathVariable Long id,
            @Valid @RequestBody DishRequest request) {

        log.info("PUT /api/menu/dishes/{}", id);

        return ResponseEntity.ok(
                dishService.updateDish(id, request));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDish(@PathVariable Long id) {

        log.info("DELETE /api/menu/dishes/{}", id);

        dishService.deleteDish(id);

        return ResponseEntity.noContent().build();

    }
}
