package com.example.backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;


@Data
@NoArgsConstructor
public class SaleItemViewDto implements Serializable {
    Integer id;
    @NotNull
    @Size(max = 60)
    String model;
    @NotNull
    String brandName;
    @NotNull
    Integer price;
    Integer ramGb;
    BigDecimal screenSizeInch;
    Integer storageGb;
    @Size(max = 30)
    String color;
    @NotNull
    Integer quantity;

    public void setModel(String model) {
        this.model = model != null && !model.trim().isEmpty() ? model.trim() : null;
    }
    public void setBrandName(String brandName) {
        this.brandName = brandName != null && !brandName.trim().isEmpty() ? brandName.trim():null;
    }
    public void setColor(String color) {
        this.color = color != null && !color.trim().isEmpty() ? color.trim() : null;
    }
}