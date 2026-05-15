package com.re.ecommerce.service;

import com.re.ecommerce.entity.Category;
import com.re.ecommerce.repository.CategoryRepository;
import com.re.ecommerce.repository.ProductRepository;
import com.re.ecommerce.service.exception.CategoryDeletionException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public List<Category> findAll() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Danh mục không tồn tại"));
    }

    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    public void deleteById(Long id) {
        if (productRepository.countByCategoryId(id) > 0) {
            throw new CategoryDeletionException("Không thể xóa danh mục đang có sản phẩm");
        }
        categoryRepository.deleteById(id);
    }
}
