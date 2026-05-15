package com.re.ecommerce.service;

import com.re.ecommerce.repository.OrderDetailRepository;
import com.re.ecommerce.repository.OrderRepository;
import com.re.ecommerce.service.dto.TopProductSalesDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    public BigDecimal getTotalRevenue() {
        return orderRepository.findTotalRevenue();
    }

    public List<TopProductSalesDto> getTopSellingProducts() {
        return orderDetailRepository.findTopSellingProducts(PageRequest.of(0, 5));
    }
}
