package com.re.ecommerce.service.specification;

import com.re.ecommerce.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class ProductSpecification {
    private ProductSpecification() {
    }

    public static Specification<Product> filter(String keyword, BigDecimal minPrice, BigDecimal maxPrice, Long categoryId) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (keyword != null && !keyword.isBlank()) {
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"));
            }
            if (minPrice != null) {
                predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates = cb.and(predicates, cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (categoryId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("category").get("id"), categoryId));
            }

            return predicates;
        };
    }
}
