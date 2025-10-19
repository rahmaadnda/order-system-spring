package com.example.ordersystem.dto.order;

import lombok.Data;
import java.math.BigDecimal;
import com.example.ordersystem.dto.product.*;


@Data
public class OrderItemDto {
    private int id;
    private ProductDto product;
    private int quantity;
    private BigDecimal price;
}
