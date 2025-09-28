package com.example.backend.services;

import com.example.backend.dtos.OrderRequestDto;
import com.example.backend.dtos.OrderResponseDto;
import com.example.backend.entities.*;
import com.example.backend.models.AuthUser;
import com.example.backend.repositories.BuyerRepository;
import com.example.backend.repositories.OrderDetailRepository;
import com.example.backend.repositories.SellerRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static com.example.backend.security.AuthHelpers.getCurrentAuthUser;


@Service
public class OrderDetailService {

    @Autowired private OrderDetailRepository orderDetailRepository;
    @Autowired private SellerRepository sellerRepository;
    @Autowired private BuyerRepository buyerRepository;
    @Autowired private OrderItemService orderItemService;
    @Autowired private ModelMapper modelMapper;

    // ===================== Fetch all orders =====================
    public List<OrderDetail> findAll() {
        return orderDetailRepository.findAll();
    }

    // ===================== Get a single order by ID =====================
    public OrderResponseDto getBuyerByOrderId(int id) {
        AuthUser currentUser = getCurrentAuthUser();
        if (currentUser == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");

        OrderDetail orderDetail = orderDetailRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        // Only buyer or seller involved in the order can view
        if (!currentUser.getId().equals(orderDetail.getBuyer().getId()) &&
                !currentUser.getId().equals(orderDetail.getSeller().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User not authorized to view this order");
        }

        return modelMapper.map(orderDetail, OrderResponseDto.class);
    }

    // ===================== Create a new order =====================
    public OrderResponseDto createOrder(OrderRequestDto orderRequestDto) {
        Buyer buyer = buyerRepository.findById(orderRequestDto.getBuyerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Buyer not found"));

        Seller seller = sellerRepository.findById(orderRequestDto.getSellerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));

        List<OrderItem> savedOrderItems = orderRequestDto.getOrderItemList().stream()
                .map(orderItemService::save)
                .toList();

        OrderDetail orderDetail = new OrderDetail();
        orderDetail.setBuyer(buyer);
        orderDetail.setSeller(seller);
        orderDetail.setOrderDate(orderRequestDto.getOrderDate());
        orderDetail.setOrderNote(orderRequestDto.getOrderNote());
        orderDetail.setShippingAddress(orderRequestDto.getShippingAddress());
        orderDetail.setOrderItems(savedOrderItems);
        orderDetail.setOrderStatus(orderRequestDto.getOrderStatus());

        OrderDetail savedOrderDetail = orderDetailRepository.save(orderDetail);
        return modelMapper.map(savedOrderDetail, OrderResponseDto.class);
    }

    // ===================== Get all orders for a buyer =====================
    public Page<OrderRequestDto> getAllBuyerOrders(int buyerId, int page, int size) {
        Buyer buyer = buyerRepository.findById(buyerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Buyer not found"));

        Sort sort = Sort.by(Sort.Order.desc("orderDate"), Sort.Order.desc("id"));
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<OrderDetail> orders = orderDetailRepository.findByBuyer(buyer, pageable);
        return orders.map(order -> modelMapper.map(order, OrderRequestDto.class));
    }

    // ===================== Get all orders for a seller =====================
    public Page<OrderRequestDto> getAllSellerOrders(int sellerId, int page, int size) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));

        Sort sort = Sort.by(Sort.Order.desc("orderDate"), Sort.Order.desc("id"));
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<OrderDetail> orders = orderDetailRepository.findBySeller(seller, pageable);
        return orders.map(order -> modelMapper.map(order, OrderRequestDto.class));
    }
}