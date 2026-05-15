package com.re.ecommerce.service.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productName) {
        super("Sản phẩm " + productName + " không đủ số lượng");
    }
}
