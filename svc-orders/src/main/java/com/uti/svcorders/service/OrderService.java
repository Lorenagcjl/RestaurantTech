package com.uti.svcorders.service;

import com.uti.svcorders.dto.OrderRequest;
import com.uti.svcorders.dto.OrderResponse;
import com.uti.svcorders.model.OrderStatus;

import java.util.List;
public interface OrderService {
    OrderResponse createOrder(OrderRequest request);

    List<OrderResponse> getAllOrders();

    OrderResponse getOrderById(Long id);

    List<OrderResponse> getOrdersByStatus(OrderStatus status);

    List<OrderResponse> getOrdersByCustomerEmail(String email);

    OrderResponse updateStatus(Long id, OrderStatus status);

    void cancelOrder(Long id);
}
