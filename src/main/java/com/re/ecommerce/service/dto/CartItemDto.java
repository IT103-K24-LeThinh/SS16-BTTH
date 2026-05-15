package com.re.ecommerce.service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CartItemDto {
    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;
    private Integer stock;

    public CartItemDto(Long productId, String productName, BigDecimal unitPrice, Integer quantity, Integer stock) {
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.stock = stock;
        this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
