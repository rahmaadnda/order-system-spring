package com.example.ordersystem.dto.cart;

import lombok.Data;

@Data
public class AddCartItemRequest {
    private int productId;
    private int quantity;
}
