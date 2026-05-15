package com.re.ecommerce.service.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequest {
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String shippingAddress;
}
