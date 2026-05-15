package com.re.ecommerce.service;

import com.re.ecommerce.entity.Product;
import com.re.ecommerce.repository.ProductRepository;
import com.re.ecommerce.service.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public Page<Product> search(String keyword, BigDecimal minPrice, BigDecimal maxPrice, Long categoryId, int page, int size) {
        int targetPage = Math.max(page, 0);
        return productRepository.findAll(
                ProductSpecification.filter(keyword, minPrice, maxPrice, categoryId),
                PageRequest.of(targetPage, size, Sort.by(Sort.Direction.DESC, "id"))
        );
    }

    public List<Product> findAllForAdmin() {
        return productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Product findById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại"));
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }
}
