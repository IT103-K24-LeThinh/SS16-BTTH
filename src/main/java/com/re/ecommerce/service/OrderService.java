package com.re.ecommerce.service;

import com.re.ecommerce.entity.Order;
import com.re.ecommerce.entity.OrderDetail;
import com.re.ecommerce.entity.Product;
import com.re.ecommerce.repository.OrderDetailRepository;
import com.re.ecommerce.repository.OrderRepository;
import com.re.ecommerce.repository.ProductRepository;
import com.re.ecommerce.service.dto.CheckoutRequest;
import com.re.ecommerce.service.exception.InsufficientStockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order checkout(CheckoutRequest request, Map<Long, Integer> cart) {
        validateRequest(request);
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng đang trống");
        }

        List<Product> products = productRepository.findAllById(cart.keySet());
        Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        Order order = new Order();
        order.setCustomerName(request.getCustomerName().trim());
        order.setCustomerEmail(request.getCustomerEmail().trim());
        order.setCustomerPhone(request.getCustomerPhone().trim());
        order.setShippingAddress(request.getShippingAddress().trim());
        order.setTotalAmount(BigDecimal.ZERO);
        order = orderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;
        List<OrderDetail> details = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Product product = productMap.get(entry.getKey());
            if (product == null) {
                throw new IllegalArgumentException("Sản phẩm không tồn tại");
            }
            int quantity = entry.getValue();
            if (quantity <= 0) {
                throw new IllegalArgumentException("Số lượng không hợp lệ");
            }
            if (product.getStock() < quantity) {
                throw new InsufficientStockException(product.getName());
            }

            product.setStock(product.getStock() - quantity);
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setQuantity(quantity);
            detail.setUnitPrice(product.getPrice());
            detail.setLineTotal(lineTotal);
            details.add(detail);

            total = total.add(lineTotal);
        }

        productRepository.saveAll(products);
        orderDetailRepository.saveAll(details);
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    private void validateRequest(CheckoutRequest request) {
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập tên người nhận");
        }
        if (request.getCustomerEmail() == null || request.getCustomerEmail().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập email");
        }
        if (request.getCustomerPhone() == null || request.getCustomerPhone().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập số điện thoại");
        }
        if (request.getShippingAddress() == null || request.getShippingAddress().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập địa chỉ giao hàng");
        }
    }
}
