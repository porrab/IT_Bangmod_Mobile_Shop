package com.example.backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@Getter
public class SaleItemCreateDto {
    @Size(max = 60)
    String model;
    @NotNull
    BrandViewDto brand;
    @NotNull
    String description;
    @NotNull
    Integer price;
    Integer ramGb;
    BigDecimal screenSizeInch;
    @NotNull
    Integer quantity;
    Integer storageGb;
    @Size(max = 40)
    String color;

    @Setter
    Integer sellerId;

    public void setModel(String model) {
        this.model = model != null && !model.trim().isEmpty() ? model.trim() : null;
    }
    public void setDescription(String description) {
        this.description = (description != null && !description.trim().isEmpty()) ? description.trim() : null;
    }
    public void setColor(String color) {
        this.color = (color != null && !color.trim().isEmpty()) ? color.trim() : null;
    }
    public void  setQuantity(Integer quantity) {
        this.quantity = (quantity == null || quantity < 0 ) ? 1 : quantity;
    }
}
