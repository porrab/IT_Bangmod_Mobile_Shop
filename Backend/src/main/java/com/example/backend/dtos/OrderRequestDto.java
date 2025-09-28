package com.example.backend.dtos;

import com.example.backend.entities.OrderItem;
import com.example.backend.entities.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDto {
    private int buyerId;
    private int sellerId;
    private LocalDateTime orderDate;
    private String shippingAddress;
    private String orderNote;
    private OrderStatus orderStatus;
    private List<OrderItem> orderItemList;
}
