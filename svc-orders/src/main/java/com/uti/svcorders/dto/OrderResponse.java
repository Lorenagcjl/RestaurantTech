package com.uti.svcorders.dto;

import com.uti.svcorders.model.OrderStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;

    private String customerName;

    private String customerEmail;

    private LocalDateTime orderDate;

    private OrderStatus status;

    private Double total;

    private List<OrderItemResponse> items;
}
