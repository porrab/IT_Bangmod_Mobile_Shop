package com.example.backend.controllers.v2;

import com.example.backend.dtos.OrderRequestDto;
import com.example.backend.dtos.OrderResponseDto;
import com.example.backend.entities.OrderDetail;
import com.example.backend.services.OrderDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RequestMapping("itb-mshop/v2/orders")
@RestController
public class OrderController {
    @Autowired
    private OrderDetailService orderDetailService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(@RequestBody OrderRequestDto orderRequestDto) {
        OrderResponseDto orderResponseDto = orderDetailService.createOrder(orderRequestDto);
        return ResponseEntity.ok(orderResponseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getAllOrders(@PathVariable Integer id) {
        OrderResponseDto orderReponseDto = orderDetailService.getBuyerByOrderId(id);
        return ResponseEntity.ok(orderReponseDto);
    }

}
