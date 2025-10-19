package com.example.ordersystem.dto.cart;

import lombok.Data;
@Data
public class CreateCartRequest {
    private String customerName;
    private String customerAddress;
}
