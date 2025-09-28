package com.example.backend.repositories;

import com.example.backend.entities.Buyer;
import com.example.backend.entities.OrderDetail;
import com.example.backend.entities.Seller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Integer> {
    Page<OrderDetail> findByBuyer(Buyer buyer, Pageable pageable);
    Page<OrderDetail> findBySeller(Seller seller, Pageable pageable);
}