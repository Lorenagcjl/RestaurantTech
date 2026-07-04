package com.uti.svcorders.service.impl;

import com.uti.svcorders.client.MenuWebClient;
import com.uti.svcorders.dto.DishResponse;
import com.uti.svcorders.dto.OrderItemRequest;
import com.uti.svcorders.dto.OrderRequest;
import com.uti.svcorders.dto.OrderResponse;
import com.uti.svcorders.exception.BusinessRuleException;
import com.uti.svcorders.exception.ResourceNotFoundException;
import com.uti.svcorders.mapper.OrderMapper;
import com.uti.svcorders.model.Order;
import com.uti.svcorders.model.OrderItem;
import com.uti.svcorders.model.OrderStatus;
import com.uti.svcorders.repository.OrderRepository;
import com.uti.svcorders.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    private final OrderMapper orderMapper;

    private final MenuWebClient menuWebClient;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request){

        log.info("Creando pedido para {}", request.getCustomerName());

        Order order = orderMapper.toEntity(request);

        List<OrderItem> items = buildOrderItems(order, request.getItems());

        order.setItems(items);

        order.setTotal(calculateTotal(items));

        Order savedOrder = orderRepository.save(order);

        log.info("Pedido creado correctamente con id {}", savedOrder.getId());

        return orderMapper.toResponse(savedOrder);

    }

    private List<OrderItem> buildOrderItems(
            Order order,
            List<OrderItemRequest> requests){

        List<OrderItem> items = new ArrayList<>();

        for(OrderItemRequest request : requests){

            DishResponse dish =
                    menuWebClient.getDishById(request.getDishId());

            if(!Boolean.TRUE.equals(dish.getAvailable())){

                throw new BusinessRuleException(
                        "El plato "
                                + dish.getName()
                                + " no está disponible.");

            }

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .dishId(dish.getId())
                    .dishName(dish.getName())
                    .unitPrice(dish.getPrice())
                    .quantity(request.getQuantity())
                    .subtotal(
                            dish.getPrice() *
                                    request.getQuantity())
                    .build();

            items.add(item);

        }

        return items;

    }

    private Double calculateTotal(List<OrderItem> items){

        return items.stream()

                .mapToDouble(OrderItem::getSubtotal)

                .sum();

    }

    private void validateStatus(Order order){

        if(order.getStatus()== OrderStatus.CANCELLED){

            throw new BusinessRuleException(

                    "El pedido ya fue cancelado."

            );

        }

        if(order.getStatus()==OrderStatus.CONFIRMED){

            throw new BusinessRuleException(

                    "El pedido ya fue entregado."

            );

        }

    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        log.info("Obteniendo todos los pedidos");

        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .toList();

    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {

        log.info("Buscando pedido {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe el pedido con id: " + id));

        return orderMapper.toResponse(order);

    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {

        log.info("Buscando pedidos con estado {}", status);

        return orderRepository.findByStatus(status)
                .stream()
                .map(orderMapper::toResponse)
                .toList();

    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomerEmail(String email) {

        log.info("Buscando pedidos del cliente {}", email);

        return orderRepository.findByCustomerEmail(email)
                .stream()
                .map(orderMapper::toResponse)
                .toList();

    }

    @Override
    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus status) {

        log.info("Actualizando estado del pedido {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe el pedido con id: " + id));

        validateStatus(order);

        order.setStatus(status);

        Order updated = orderRepository.save(order);

        log.info("Estado actualizado correctamente");

        return orderMapper.toResponse(updated);

    }

    @Override
    @Transactional
    public void cancelOrder(Long id) {

        log.info("Cancelando pedido {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe el pedido con id: " + id));

        validateStatus(order);

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);

        log.info("Pedido cancelado correctamente");

    }
}
