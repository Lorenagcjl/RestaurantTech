package com.uti.svcorders.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
    private Long dishId;

    private String dishName;

    private Integer quantity;

    private Double unitPrice;

    private Double subtotal;
}
