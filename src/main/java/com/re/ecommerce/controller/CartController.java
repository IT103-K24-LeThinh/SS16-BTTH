package com.re.ecommerce.controller;

import com.re.ecommerce.entity.Order;
import com.re.ecommerce.service.CartService;
import com.re.ecommerce.service.OrderService;
import com.re.ecommerce.service.dto.CheckoutRequest;
import com.re.ecommerce.service.exception.InsufficientStockException;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final OrderService orderService;

    @GetMapping("/cart")
    public String cartPage(Model model, HttpSession session) {
        var items = cartService.getCartItems(session);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", cartService.getTotal(items));
        return "client/cart";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long productId, @RequestParam int quantity, RedirectAttributes redirectAttributes, HttpSession session) {
        cartService.updateItem(session, productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật giỏ hàng");
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId, RedirectAttributes redirectAttributes, HttpSession session) {
        cartService.removeItem(session, productId);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm khỏi giỏ hàng");
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkoutPage(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        var items = cartService.getCartItems(session);
        if (items.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng đang trống");
            return "redirect:/cart";
        }
        model.addAttribute("checkoutRequest", new CheckoutRequest());
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", cartService.getTotal(items));
        return "client/checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@ModelAttribute CheckoutRequest checkoutRequest, RedirectAttributes redirectAttributes, HttpSession session) {
        try {
            Order order = orderService.checkout(checkoutRequest, cartService.getCartSnapshot(session));
            cartService.clear(session);
            redirectAttributes.addFlashAttribute("successMessage", "Đặt hàng thành công. Mã đơn: " + order.getId());
            return "redirect:/";
        } catch (InsufficientStockException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/cart";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/checkout";
        }
    }
}
