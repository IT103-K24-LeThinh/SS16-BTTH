package com.re.ecommerce.repository;

import com.re.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("select coalesce(sum(o.totalAmount), 0) from CustomerOrder o")
    BigDecimal findTotalRevenue();
}
