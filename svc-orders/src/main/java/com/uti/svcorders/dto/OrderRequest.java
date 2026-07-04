package com.uti.svcorders.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    @NotBlank(message = "El nombre del cliente es obligatorio.")
    private String customerName;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "Correo inválido.")
    private String customerEmail;

    @Valid
    @NotEmpty(message = "Debe ingresar al menos un plato.")
    private List<OrderItemRequest> items;
}
