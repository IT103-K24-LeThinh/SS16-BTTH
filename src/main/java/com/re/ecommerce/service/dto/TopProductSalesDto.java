package com.re.ecommerce.service.dto;

import java.math.BigDecimal;

public record TopProductSalesDto(Long productId, String productName, Long totalQuantity, BigDecimal totalRevenue) {
}
