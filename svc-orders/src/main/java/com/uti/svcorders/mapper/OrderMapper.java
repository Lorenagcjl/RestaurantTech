package com.uti.svcorders.mapper;

import com.uti.svcorders.dto.OrderItemResponse;
import com.uti.svcorders.dto.OrderRequest;
import com.uti.svcorders.dto.OrderResponse;
import com.uti.svcorders.model.Order;
import com.uti.svcorders.model.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {
    public Order toEntity(OrderRequest request){

        return Order.builder()
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .build();

    }

    public OrderResponse toResponse(Order order){

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(this::toItemResponse)
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .total(order.getTotal())
                .items(items)
                .build();

    }

    private OrderItemResponse toItemResponse(OrderItem item){

        return OrderItemResponse.builder()
                .dishId(item.getDishId())
                .dishName(item.getDishName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .build();

    }
}
