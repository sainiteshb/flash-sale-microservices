package com.example.order_service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private Integer quantity;
    private String status;

    public Order(){}

    public Order(Long productId, Integer quantity, String status){
        this.productId = productId;
        this.quantity = quantity;
        this.status = status;

    }

    public Long getId(){return id;}
    public Long getProductId(){return productId;}
    public Integer getQuantity(){return quantity;}
    public String getStatus(){return status;}
}
