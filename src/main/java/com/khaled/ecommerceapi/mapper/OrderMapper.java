package com.khaled.ecommerceapi.mapper;

import com.khaled.ecommerceapi.dto.order.OrderItemResponse;
import com.khaled.ecommerceapi.dto.order.OrderResponse;
import com.khaled.ecommerceapi.dto.product.ProductResponse;
import com.khaled.ecommerceapi.order.Order;
import com.khaled.ecommerceapi.order.OrderItem;

import java.util.List;

public class OrderMapper {

    public static OrderResponse toResponse(Order order) { // Wandelt Order-Entity in OrderResponse-DTO um

        List<OrderItemResponse> itemResponses = order.getItems().stream() // Items als Stream
                .map(OrderMapper::toItemResponse) // Jedes Item in DTO umwandeln
                .toList(); // In Liste sammeln

        return new OrderResponse( // Neues OrderResponse-DTO erstellen
                order.getId(), // ID übernehmen
                order.getCreatedAt(), // createdAt übernehmen
                order.getStatus(), // status übernehmen
                order.getTotalPrice(), // totalPrice übernehmen
                itemResponses
        );
    }

    private static OrderItemResponse toItemResponse(OrderItem item) {

        ProductResponse productDto = new ProductResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getDescription(),
                item.getProduct().getPrice(),
                item.getProduct().getQuantity()
        );

        return new OrderItemResponse(
                item.getId(),
                productDto,
                item.getQuantity(),
                item.getPriceAtPurchase()

        );
    }

}
