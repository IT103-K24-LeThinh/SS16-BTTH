package com.re.ecommerce.repository;

import com.re.ecommerce.entity.OrderDetail;
import com.re.ecommerce.service.dto.TopProductSalesDto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    @Query("""
            select new com.re.ecommerce.service.dto.TopProductSalesDto(
                od.product.id,
                od.product.name,
                sum(od.quantity),
                sum(od.lineTotal)
            )
            from OrderDetail od
            group by od.product.id, od.product.name
            order by sum(od.quantity) desc
            """)
    List<TopProductSalesDto> findTopSellingProducts(Pageable pageable);
}
