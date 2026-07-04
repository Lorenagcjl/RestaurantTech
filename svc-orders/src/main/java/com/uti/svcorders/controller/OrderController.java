package com.uti.svcorders.controller;

import com.uti.svcorders.dto.OrderRequest;
import com.uti.svcorders.dto.OrderResponse;
import com.uti.svcorders.model.OrderStatus;
import com.uti.svcorders.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request){

        log.info("POST /api/orders");

        OrderResponse response = orderService.createOrder(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(){

        log.info("GET /api/orders");

        return ResponseEntity.ok(
                orderService.getAllOrders());

    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long id){

        log.info("GET /api/orders/{}", id);

        return ResponseEntity.ok(
                orderService.getOrderById(id));

    }

    @GetMapping("/customer/{email}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomerEmail(
            @PathVariable String email){

        log.info("GET /api/orders/customer/{}", email);

        return ResponseEntity.ok(
                orderService.getOrdersByCustomerEmail(email));

    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderResponse>> getOrdersByStatus(
            @PathVariable OrderStatus status){

        log.info("GET /api/orders/status/{}", status);

        return ResponseEntity.ok(
                orderService.getOrdersByStatus(status));

    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status){

        log.info("PATCH /api/orders/{}/status", id);

        return ResponseEntity.ok(
                orderService.updateStatus(id, status));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable Long id){

        log.info("DELETE /api/orders/{}", id);

        orderService.cancelOrder(id);

        return ResponseEntity.noContent().build();

    }
}
