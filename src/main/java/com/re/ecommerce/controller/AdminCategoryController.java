package com.re.ecommerce.controller;

import com.re.ecommerce.entity.Category;
import com.re.ecommerce.service.CategoryService;
import com.re.ecommerce.service.exception.CategoryDeletionException;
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

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {
    private final CategoryService categoryService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("isEdit", false);
        return "admin/categories/form";
    }

    @PostMapping
    public String create(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        if (category.getName() == null || category.getName().isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Tên danh mục không được để trống");
            return "redirect:/admin/categories/create";
        }
        try {
            categoryService.save(category);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm danh mục thành công");
            return "redirect:/admin/categories";
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể lưu danh mục");
            return "redirect:/admin/categories/create";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        model.addAttribute("isEdit", true);
        return "admin/categories/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        if (category.getName() == null || category.getName().isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Tên danh mục không được để trống");
            return "redirect:/admin/categories/" + id + "/edit";
        }
        try {
            Category target = categoryService.findById(id);
            target.setName(category.getName());
            target.setDescription(category.getDescription());
            categoryService.save(target);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật danh mục thành công");
            return "redirect:/admin/categories";
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể cập nhật danh mục");
            return "redirect:/admin/categories/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa danh mục thành công");
        } catch (CategoryDeletionException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
