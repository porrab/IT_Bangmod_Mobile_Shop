package com.example.backend.dtos;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaleItemUpdateDto {
    @NotNull
    @Size(max = 60)
    String model;
    @NotNull
    String brandName;
    @NotNull
    String description;
    @NotNull
    Integer price;
    Integer ramGb;
    BigDecimal screenSizeInch;
    Integer storageGb;
    @Size(max = 30)
    String color;
    @NotNull
    Integer quantity;
    List<SaleItemImageRequest> images;
}
