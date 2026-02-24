package com.khaled.ecommerceapi.dto.order;

import com.khaled.ecommerceapi.dto.product.ProductResponse;
import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        ProductResponse product,
        Integer quantity,
        BigDecimal priceAtPurchase
) {
}
