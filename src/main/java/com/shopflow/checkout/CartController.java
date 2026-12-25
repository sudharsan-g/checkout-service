package com.shopflow.checkout;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart/{customerId}")
public class CartController {

    private final CartService cart;

    public CartController(CartService cart) {
        this.cart = cart;
    }

    @GetMapping
    public CartResult contents(@PathVariable String customerId) {
        return cart.contents(customerId);
    }

    @PostMapping("/items")
    public CartResult add(@PathVariable String customerId, @RequestBody AddToCartRequest item) {
        return cart.addItem(customerId, item);
    }

    @DeleteMapping("/items/{sku}")
    public CartResult remove(@PathVariable String customerId, @PathVariable String sku) {
        return cart.removeItem(customerId, sku);
    }

    @PostMapping("/purchase")
    public CartResult purchase(@PathVariable String customerId) {
        return cart.purchase(customerId);
    }
}
