package com.example.ordersystem.dto.cart;

import lombok.Data;
import com.example.ordersystem.dto.product.*;

@Data
public class CartItemDto {
    private int id;
    private ProductDto product;
    private int quantity;
}
