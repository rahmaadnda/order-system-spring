package com.example.ordersystem.dto.cart;

import lombok.Data;
import java.util.List;

@Data
public class CartDto {
    private int id;
    private String customerName;
    private String customerAddress;
    private List<CartItemDto> items;
}