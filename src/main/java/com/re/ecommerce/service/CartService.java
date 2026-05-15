package com.re.ecommerce.service;

import com.re.ecommerce.entity.Product;
import com.re.ecommerce.repository.ProductRepository;
import com.re.ecommerce.service.dto.CartItemDto;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {
    private static final String CART_KEY = "SHOPPING_CART";

    private final ProductRepository productRepository;

    public void addItem(HttpSession session, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }
        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại"));
        Map<Long, Integer> cart = getOrCreateCart(session);
        int current = cart.getOrDefault(product.getId(), 0);
        cart.put(product.getId(), current + quantity);
    }

    public void updateItem(HttpSession session, Long productId, int quantity) {
        Map<Long, Integer> cart = getOrCreateCart(session);
        if (quantity <= 0) {
            cart.remove(productId);
            return;
        }
        cart.put(productId, quantity);
    }

    public void removeItem(HttpSession session, Long productId) {
        getOrCreateCart(session).remove(productId);
    }

    public void clear(HttpSession session) {
        session.removeAttribute(CART_KEY);
    }

    public boolean isEmpty(HttpSession session) {
        return getOrCreateCart(session).isEmpty();
    }

    public int getCartCount(HttpSession session) {
        return getOrCreateCart(session).values().stream().mapToInt(Integer::intValue).sum();
    }

    public Map<Long, Integer> getCartSnapshot(HttpSession session) {
        return new LinkedHashMap<>(getOrCreateCart(session));
    }

    public List<CartItemDto> getCartItems(HttpSession session) {
        Map<Long, Integer> cart = getOrCreateCart(session);
        if (cart.isEmpty()) {
            return new ArrayList<>();
        }

        List<Product> products = productRepository.findAllById(cart.keySet());
        Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        List<CartItemDto> items = new ArrayList<>();
        List<Long> removedProductIds = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Product product = productMap.get(entry.getKey());
            if (product == null) {
                removedProductIds.add(entry.getKey());
                continue;
            }
            items.add(new CartItemDto(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    entry.getValue(),
                    product.getStock()
            ));
        }

        removedProductIds.forEach(cart::remove);
        return items;
    }

    public BigDecimal getTotal(List<CartItemDto> items) {
        return items.stream()
                .map(CartItemDto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getOrCreateCart(HttpSession session) {
        Object rawCart = session.getAttribute(CART_KEY);
        if (rawCart instanceof Map<?, ?> cart) {
            return (Map<Long, Integer>) cart;
        }
        Map<Long, Integer> newCart = new LinkedHashMap<>();
        session.setAttribute(CART_KEY, newCart);
        return newCart;
    }
}
