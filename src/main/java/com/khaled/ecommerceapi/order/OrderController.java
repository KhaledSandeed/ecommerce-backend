package com.khaled.ecommerceapi.order; // Paket

import com.khaled.ecommerceapi.dto.order.OrderResponse; // DTO
import com.khaled.ecommerceapi.mapper.OrderMapper; // Mapper
import jakarta.validation.Valid; // Validation
import lombok.RequiredArgsConstructor; // DI
import org.springframework.http.HttpStatus; // Status
import org.springframework.web.bind.annotation.*; // REST

@RestController // REST Controller
@RequestMapping("/api/orders") // Basis-URL
@RequiredArgsConstructor // DI
public class OrderController {

    private final OrderService orderService; // Service mit Business-Logik

    @PostMapping // HTTP POST
    @ResponseStatus(HttpStatus.CREATED) // 201
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) { // Gibt DTO zurück
        Order order = orderService.createOrder(request); // Order erstellen
        return OrderMapper.toResponse(order); // Entity -> DTO
    }
}