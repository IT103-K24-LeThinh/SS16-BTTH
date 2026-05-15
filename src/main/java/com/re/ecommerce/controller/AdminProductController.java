package com.re.ecommerce.controller;

import com.re.ecommerce.entity.Category;
import com.re.ecommerce.entity.Product;
import com.re.ecommerce.service.CategoryService;
import com.re.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {
    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAllForAdmin());
        return "admin/products/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        Product product = new Product();
        product.setCategory(new Category());
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("isEdit", false);
        return "admin/products/form";
    }

    @PostMapping
    public String create(@ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            mapAndValidate(product);
            productService.save(product);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm sản phẩm thành công");
            return "redirect:/admin/products";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/admin/products/create";
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể lưu sản phẩm");
            return "redirect:/admin/products/create";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("isEdit", true);
        return "admin/products/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            Product target = productService.findById(id);
            target.setName(product.getName());
            target.setDescription(product.getDescription());
            target.setPrice(product.getPrice());
            target.setStock(product.getStock());
            target.setCategory(product.getCategory());
            mapAndValidate(target);
            productService.save(target);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật sản phẩm thành công");
            return "redirect:/admin/products";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/admin/products/" + id + "/edit";
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể cập nhật sản phẩm");
            return "redirect:/admin/products/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa sản phẩm thành công");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa sản phẩm đã phát sinh dữ liệu đơn hàng");
        }
        return "redirect:/admin/products";
    }

    private void mapAndValidate(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá sản phẩm không hợp lệ");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new IllegalArgumentException("Tồn kho không hợp lệ");
        }
        if (product.getCategory() == null || product.getCategory().getId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục");
        }
        product.setCategory(categoryService.findById(product.getCategory().getId()));
    }
}
