package com.example.backend.dtos;

import com.example.backend.entities.OrderItem;
import com.example.backend.entities.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDto {
    private int buyerId;
    private SellerResponseDto seller;
    private LocalDate orderDate;
    private String shippingAddress;
    private String orderNote;
    private OrderStatus orderStatus;
    private List<OrderItem> orderItemList;
}
