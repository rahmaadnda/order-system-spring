package com.example.ordersystem.service;

import com.example.ordersystem.dto.cart.*;
import com.example.ordersystem.dto.order.OrderDto;
import com.example.ordersystem.dto.order.OrderItemDto;
import com.example.ordersystem.dto.product.ProductDto;
import com.example.ordersystem.model.*;
import com.example.ordersystem.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository, OrderRepository orderRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public Cart createCart(CreateCartRequest request) {
        Cart cart = new Cart();
        cart.setCustomerName(request.getCustomerName());
        cart.setCustomerAddress(request.getCustomerAddress());
        return cartRepository.save(cart);
    }

    public List<CartDto> getAllCarts() {
        return cartRepository.findAll().stream()
                .map(this::toCartDto)
                .collect(Collectors.toList());
    }

    public CartDto getCartById(int id) {
        Cart cart = findCartById(id);
        return toCartDto(cart);
    }

    @Transactional
    public CartDto addItemToCart(int cartId, AddCartItemRequest request) {
        Cart cart = findCartById(cartId);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId()==product.getId())
                .findFirst()
                .orElse(new CartItem());

        if (cartItem.getId() == 0) {
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
            cart.getItems().add(cartItem);
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
        }
        
        cartRepository.save(cart); 
        return toCartDto(cart);
    }

    @Transactional
    public OrderDto placeOrder(int cartId) {
        Cart cart = findCartById(cartId);
        if (cart.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot place an order with an empty cart");
        }

        BigDecimal totalPrice = cart.getItems().stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order();
        order.setCustomerName(cart.getCustomerName());
        order.setCustomerAddress(cart.getCustomerAddress());
        order.setTotalPrice(totalPrice);

        List<OrderItem> orderItems = cart.getItems().stream().map(cartItem -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()))); 
            return orderItem;
        }).collect(Collectors.toList());
        
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        cartRepository.delete(cart);

        return toOrderDto(savedOrder);
    }

    private Cart findCartById(int id) {
        return cartRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
    }
    
private CartDto toCartDto(Cart cart) {
        CartDto dto = new CartDto();
        dto.setId(cart.getId());
        dto.setCustomerName(cart.getCustomerName());
        dto.setCustomerAddress(cart.getCustomerAddress());
        dto.setItems(cart.getItems().stream().map(this::toCartItemDto).collect(Collectors.toList()));
        return dto;
    }
    
    private CartItemDto toCartItemDto(CartItem item) {
        CartItemDto dto = new CartItemDto();
        dto.setId(item.getId());
        dto.setQuantity(item.getQuantity());
        dto.setProduct(toProductDto(item.getProduct()));
        return dto;
    }

    private ProductDto toProductDto(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setType(product.getType());
        dto.setPrice(product.getPrice());
        return dto;
    }

    private OrderDto toOrderDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerAddress(order.getCustomerAddress());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setItems(order.getItems().stream().map(this::toOrderItemDto).collect(Collectors.toList()));
        return dto;
    }

    private OrderItemDto toOrderItemDto(OrderItem item) {
        OrderItemDto dto = new OrderItemDto();
        dto.setId(item.getId());
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice()); 
        dto.setProduct(toProductDto(item.getProduct()));
        return dto;
    }
}