package com.example.ordersystem.dto.product;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductDto {
    private int id;
    private String name;
    private String type;
    private BigDecimal price;
}
