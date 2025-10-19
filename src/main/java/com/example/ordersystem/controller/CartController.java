package com.example.ordersystem.controller;

import com.example.ordersystem.dto.cart.AddCartItemRequest;
import com.example.ordersystem.dto.cart.CartDto;
import com.example.ordersystem.dto.cart.CreateCartRequest;
import com.example.ordersystem.dto.order.OrderDto;
import com.example.ordersystem.model.Cart;
import com.example.ordersystem.service.CartService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
public class CartController {
    
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cart createCart(@RequestBody CreateCartRequest request) {
        return cartService.createCart(request);
    }

    @GetMapping
    public List<CartDto> getAllCarts() {
        return cartService.getAllCarts();
    }

    @GetMapping("/{id}")
    public CartDto getCartById(@PathVariable("id") int id) {
        return cartService.getCartById(id);
    }

    @PostMapping("/{id}/add-item")
    public CartDto addItemToCart(@PathVariable("id") int id, @RequestBody AddCartItemRequest request) {
        return cartService.addItemToCart(id, request);
    }

    @PostMapping("/{id}/place-order")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto placeOrder(@PathVariable("id") int id) {
        return cartService.placeOrder(id);
    }
}