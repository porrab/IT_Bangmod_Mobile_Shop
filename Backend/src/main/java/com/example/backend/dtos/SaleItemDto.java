package com.example.backend.dtos;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Setter
@Getter
public class SaleItemDto {
    private Integer id;
    private String model;
    private String brand;
    private String description;
    private Integer price;
    private Integer ramGb;
    private BigDecimal screenSizeInch;
    private Integer storageGb;
    private String color;
    private Integer quantity;
    private List<SaleItemImageDto> saleItemImages;
    private Instant createdOn;
    private Instant updatedOn;

    public SaleItemDto(Integer id, String model, String brand, String description, Integer price, Integer ramGb,
                       BigDecimal screenSizeInch, Integer storageGb, String color, Integer quantity,
                       List<SaleItemImageDto> saleItemImages, Instant createdOn, Instant updatedOn) {
        this.id = id;
        this.model = model;
        this.brand = brand;
        this.description = description;
        this.price = price;
        this.ramGb = ramGb;
        this.screenSizeInch = screenSizeInch;
        this.storageGb = storageGb;
        this.color = color;
        this.quantity = quantity;
        this.saleItemImages = saleItemImages;
        this.createdOn = createdOn;
        this.updatedOn = updatedOn;
    }


}


