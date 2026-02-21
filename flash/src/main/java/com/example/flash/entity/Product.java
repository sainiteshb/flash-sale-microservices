package com.example.flash.entity;

import jakarta.persistence.*;

import javax.annotation.processing.Generated;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true)
    private String name;

    @Column(nullable = false)
    private Integer stockQuantity;

    public Product(){}

    public Product(String name, Integer stockQuantity){
        this.name = name;
        this.stockQuantity = stockQuantity;

    }

    public Long getId(){return id;}
    public String getName(){return name;}
    public Integer getStockQuantity(){return stockQuantity;}

    public void setStockQuantity(Integer stockQuantity){
        this.stockQuantity = stockQuantity;
    }

}
