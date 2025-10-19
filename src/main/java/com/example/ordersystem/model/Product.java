package com.example.ordersystem.model;

import jakarta.persistence.*;
import lombok.Data; 
import java.math.BigDecimal;

@Data 
@Table(name = "product")
@Entity 
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String type;
    private BigDecimal price;
}