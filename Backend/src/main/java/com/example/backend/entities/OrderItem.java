package com.example.backend.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int no;
    @ManyToOne
    private SaleItem saleItem;
    @ManyToOne
    private OrderDetail orderDetail;
    private int quantity;
    private int price;
    private String description;


}